package software.ulpgc.chess.authenticationservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.authenticationservice.architecture.ports.AccountStore;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangeEmailUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangePasswordUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CreateAccountUseCase;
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

public class Main {
    static void main() throws SQLException {
        Settings settings = new Settings(System.getenv());
        DataSource database = settings.database();
        AccountStore accounts = new PostgresAccountStore(database);
        SessionStore sessions = new PostgresSessionStore(database);
        Javalin.create(config -> init(config, accounts, sessions, new Pbkdf2PasswordHasher())).start(settings.port());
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
        ErrorResponses.registerIn(config);
    }
}
