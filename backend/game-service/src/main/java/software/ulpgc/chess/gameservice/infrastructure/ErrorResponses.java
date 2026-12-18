package software.ulpgc.chess.gameservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.chess.gameservice.architecture.usecases.GameNotFoundException;
import software.ulpgc.chess.gameservice.architecture.usecases.GameOverException;
import software.ulpgc.chess.gameservice.architecture.usecases.IllegalMoveException;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.InvalidServiceKeyException;

import java.time.format.DateTimeParseException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ErrorResponses {
    private static final Logger LOGGER = LoggerFactory.getLogger(ErrorResponses.class);
    private static final Map<Class<? extends Exception>, Integer> STATUSES = Map.ofEntries(
            Map.entry(IllegalArgumentException.class, 400),
            Map.entry(IllegalMoveException.class, 400),
            Map.entry(InvalidServiceKeyException.class, 401),
            Map.entry(GameNotFoundException.class, 404),
            Map.entry(EndpointNotFound.class, 404),
            Map.entry(GameOverException.class, 409)
    );

    public static void registerIn(JavalinConfig config) {
        STATUSES.forEach((type, status) -> register(config, type, status));
        config.routes.exception(DateTimeParseException.class, (exception, context) -> write(context, 400, "Invalid date"));
        config.routes.exception(JsonParseException.class, (exception, context) -> write(context, 400, "Invalid JSON"));
        config.routes.exception(Exception.class, ErrorResponses::unexpected);
    }

    private static <T extends Exception> void register(JavalinConfig config, Class<T> type, int status) {
        config.routes.exception(type, (exception, context) -> write(context, status, exception.getMessage()));
    }

    private static void unexpected(Exception exception, Context context) {
        LOGGER.error("Unexpected error", exception);
        write(context, 500, "Internal server error");
    }

    private static void write(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
