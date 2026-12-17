package software.ulpgc.chess.userservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;
import software.ulpgc.chess.userservice.architecture.usecases.DeleteUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RetrieveUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.UpdateUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.UserAlreadyExistsException;
import software.ulpgc.chess.userservice.architecture.usecases.UserNotFoundException;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.AuthenticatedEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.DeleteUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RegisterUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RetrieveCurrentUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RetrieveUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.UpdateUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.HttpPlayerGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.InvalidSessionException;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.PostgresUserStore;

import javax.sql.DataSource;
import java.io.UncheckedIOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    static void main() throws SQLException {
        UserStore store = new PostgresUserStore(database("users"));
        PlayerGateway players = new HttpPlayerGateway(setting("PLAYER_SERVICE_URL", "http://localhost:8084"), serviceKey());
        HttpAuthenticationGateway authentication = new HttpAuthenticationGateway(setting("AUTHENTICATION_SERVICE_URL", "http://localhost:8083"));
        Javalin.create(config -> init(config, store, players, authentication)).start(Integer.parseInt(setting("PORT", "8082")));
    }

    private static String serviceKey() {
        if (!System.getenv().containsKey("SERVICE_KEY")) LOGGER.warn("SERVICE_KEY is not set: using the default key, which must not be used in production");
        return setting("SERVICE_KEY", "local-service-key");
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

    static void init(JavalinConfig config, UserStore store, PlayerGateway players, HttpAuthenticationGateway authentication) {
        config.routes.post("/v1/users", new AuthenticatedEndPoint(authentication, new RegisterUserEndPoint(new RegisterUserUseCase(store, players))));
        config.routes.get("/v1/users/current", new AuthenticatedEndPoint(authentication, new RetrieveCurrentUserEndPoint(new RetrieveUserUseCase(store))));
        config.routes.get("/v1/users/{nickname}", new RetrieveUserEndPoint(new RetrieveUserUseCase(store)));
        config.routes.put("/v1/users/current", new AuthenticatedEndPoint(authentication, new UpdateUserEndPoint(new UpdateUserUseCase(store))));
        config.routes.delete("/v1/users/current", new AuthenticatedEndPoint(authentication, new DeleteUserEndPoint(new DeleteUserUseCase(store))));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(InvalidSessionException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(UserNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EndpointNotFound.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(UserAlreadyExistsException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(UncheckedIOException.class, (exception, context) -> error(context, 503, exception.getMessage()));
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
