package software.ulpgc.chess.playerservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.chess.playerservice.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.PlayerAlreadyExistsException;
import software.ulpgc.chess.playerservice.architecture.usecases.PlayerNotFoundException;
import software.ulpgc.chess.playerservice.architecture.usecases.RecordResultUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.ResultAlreadyRecordedException;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.InternalEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.InvalidServiceKeyException;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.CreatePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RecordResultEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RetrievePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.PostgresPlayerStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    static void main() throws SQLException {
        PlayerStore store = new PostgresPlayerStore(database("players"));
        Javalin.create(config -> init(config, store, serviceKey())).start(Integer.parseInt(setting("PORT", "8084")));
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

    static void init(JavalinConfig config, PlayerStore store, String serviceKey) {
        config.routes.post("/v1/players", new InternalEndPoint(serviceKey, new CreatePlayerEndPoint(new CreatePlayerUseCase(store))));
        config.routes.get("/v1/players/{nickname}", new RetrievePlayerEndPoint(new RetrievePlayerUseCase(store)));
        config.routes.post("/v1/results", new InternalEndPoint(serviceKey, new RecordResultEndPoint(new RecordResultUseCase(store))));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(InvalidServiceKeyException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(PlayerNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EndpointNotFound.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(PlayerAlreadyExistsException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(ResultAlreadyRecordedException.class, (exception, context) -> error(context, 409, exception.getMessage()));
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
