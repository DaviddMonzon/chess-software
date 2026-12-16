package software.ulpgc.chess.gameservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;
import software.ulpgc.chess.gameservice.architecture.usecases.CreateGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.GameNotFoundException;
import software.ulpgc.chess.gameservice.architecture.usecases.GameOverException;
import software.ulpgc.chess.gameservice.architecture.usecases.IllegalMoveException;
import software.ulpgc.chess.gameservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.ResignGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveScoresheetUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.InternalEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.InvalidServiceKeyException;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.CreateGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.MakeMoveEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.ResignGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrieveGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrieveScoresheetEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.PostgresGameStore;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    static void main() throws SQLException {
        GameStore store = new PostgresGameStore(database("games"));
        Javalin.create(config -> init(config, store, serviceKey())).start(Integer.parseInt(setting("PORT", "8080")));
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

    static void init(JavalinConfig config, GameStore store, String serviceKey) {
        config.routes.post("/v1/games", new InternalEndPoint(serviceKey, new CreateGameEndPoint(new CreateGameUseCase(store))));
        config.routes.get("/v1/games/{id}", new RetrieveGameEndPoint(new RetrieveGameUseCase(store)));
        config.routes.get("/v1/games/{id}/scoresheet", new InternalEndPoint(serviceKey, new RetrieveScoresheetEndPoint(new RetrieveScoresheetUseCase(store))));
        config.routes.post("/v1/games/{id}/moves", new InternalEndPoint(serviceKey, new MakeMoveEndPoint(new MakeMoveUseCase(store))));
        config.routes.post("/v1/games/{id}/resignation", new InternalEndPoint(serviceKey, new ResignGameEndPoint(new ResignGameUseCase(store))));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(DateTimeParseException.class, (exception, context) -> error(context, 400, "Invalid date"));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(IllegalMoveException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(InvalidServiceKeyException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(GameNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EndpointNotFound.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(GameOverException.class, (exception, context) -> error(context, 409, exception.getMessage()));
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
