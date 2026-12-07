package software.ulpgc.chess.authenticationservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidCredentialsException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidSessionException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogInUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogOutUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.RetrieveSessionUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.CreateAccountEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.LogInEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.LogOutEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints.RetrieveSessionEndPoint;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.hashing.Pbkdf2PasswordHasher;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.SqliteAccountStore;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence.SqliteSessionStore;

import java.io.File;
import java.sql.SQLException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        File database = new File("authentication.db");
        AccountStore accounts = new SqliteAccountStore(database);
        SessionStore sessions = new SqliteSessionStore(database);
        Javalin.create(config -> init(config, accounts, sessions, new Pbkdf2PasswordHasher())).start(8083);
    }

    private static void init(JavalinConfig config, AccountStore accounts, SessionStore sessions, PasswordHasher hasher) {
        config.routes.post("/accounts", new CreateAccountEndPoint(new CreateAccountUseCase(accounts, hasher)));
        config.routes.post("/sessions", new LogInEndPoint(new LogInUseCase(accounts, sessions, hasher)));
        config.routes.get("/sessions/current", new RetrieveSessionEndPoint(new RetrieveSessionUseCase(sessions)));
        config.routes.delete("/sessions/current", new LogOutEndPoint(new LogOutUseCase(sessions)));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(InvalidCredentialsException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(InvalidSessionException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(IllegalStateException.class, (exception, context) -> error(context, 409, exception.getMessage()));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
