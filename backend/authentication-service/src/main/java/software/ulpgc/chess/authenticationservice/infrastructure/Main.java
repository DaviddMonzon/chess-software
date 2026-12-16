package software.ulpgc.chess.authenticationservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;
import software.ulpgc.chess.authenticationservice.architecture.usecases.AccountAlreadyExistsException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangeEmailUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangePasswordUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.EmailAlreadyInUseException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.IncorrectPasswordException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidCredentialsException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidSessionException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogInUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogOutUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.RetrieveSessionUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.AuthenticatedEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.ChangeEmailEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.ChangePasswordEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.CloseAccountEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.CreateAccountEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.LogInEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.LogOutEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.RetrieveSessionEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.hashing.Pbkdf2PasswordHasher;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.PostgresAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.PostgresSessionStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    static void main() throws SQLException {
        DataSource database = database("authentication");
        AccountStore accounts = new PostgresAccountStore(database);
        SessionStore sessions = new PostgresSessionStore(database);
        Javalin.create(config -> init(config, accounts, sessions, new Pbkdf2PasswordHasher())).start(Integer.parseInt(setting("PORT", "8083")));
    }

    private static String setting(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }

    private static DataSource database(String name) {
        PGSimpleDataSource database = new PGSimpleDataSource();
        database.setURL(setting("DATABASE_URL", "jdbc:postgresql://localhost:5432/" + name));
        database.setUser(setting("DATABASE_USER", name));
        database.setPassword(Optional.ofNullable(System.getenv("DATABASE_PASSWORD")).orElseThrow(() -> new IllegalStateException("DATABASE_PASSWORD is not set")));
        return database;
    }

    static void init(JavalinConfig config, AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        RetrieveSessionUseCase retrieveSession = new RetrieveSessionUseCase(sessions);
        config.routes.post("/v1/accounts", new CreateAccountEndPoint(new CreateAccountUseCase(accounts, hasher)));
        config.routes.put("/v1/accounts/current/password", new AuthenticatedEndPoint(retrieveSession, new ChangePasswordEndPoint(new ChangePasswordUseCase(accounts, sessions, hasher))));
        config.routes.put("/v1/accounts/current/email", new AuthenticatedEndPoint(retrieveSession, new ChangeEmailEndPoint(new ChangeEmailUseCase(accounts, sessions, hasher))));
        config.routes.post("/v1/accounts/current/closure", new AuthenticatedEndPoint(retrieveSession, new CloseAccountEndPoint(new CloseAccountUseCase(accounts, sessions, hasher))));
        config.routes.post("/v1/sessions", new LogInEndPoint(new LogInUseCase(accounts, sessions, hasher)));
        config.routes.get("/v1/sessions/current", new RetrieveSessionEndPoint(retrieveSession));
        config.routes.delete("/v1/sessions/current", new LogOutEndPoint(new LogOutUseCase(sessions)));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(InvalidCredentialsException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(InvalidSessionException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(IncorrectPasswordException.class, (exception, context) -> error(context, 403, exception.getMessage()));
        config.routes.exception(AccountAlreadyExistsException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(EndpointNotFound.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EmailAlreadyInUseException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(Exception.class, Main::unexpectedError);
    }

    private static void unexpectedError(Exception exception, Context context) {
        LOGGER.error("Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
