package software.ulpgc.chess.authenticationservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.chess.authenticationservice.architecture.usecases.AccountAlreadyExistsException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.EmailAlreadyInUseException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.IncorrectPasswordException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidCredentialsException;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidSessionException;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ErrorResponses {
    private static final Logger LOGGER = LoggerFactory.getLogger(ErrorResponses.class);
    private static final Map<Class<? extends Exception>, Integer> STATUSES = Map.ofEntries(
            Map.entry(IllegalArgumentException.class, 400),
            Map.entry(InvalidCredentialsException.class, 401),
            Map.entry(InvalidSessionException.class, 401),
            Map.entry(IncorrectPasswordException.class, 403),
            Map.entry(EndpointNotFound.class, 404),
            Map.entry(AccountAlreadyExistsException.class, 409),
            Map.entry(EmailAlreadyInUseException.class, 409)
    );

    public static void registerIn(JavalinConfig config) {
        STATUSES.forEach((type, status) -> register(config, type, status));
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
