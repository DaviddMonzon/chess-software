package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RefusalText;

import java.util.Map;
import java.util.Optional;

public class Json {
    private static final Gson GSON = new Gson();
    private static final Map<Refusal, Integer> STATUSES = Map.of(
            Refusal.InvalidSession, 401,
            Refusal.IllegalMove, 400,
            Refusal.NotAPlayer, 403,
            Refusal.MatchNotFound, 404,
            Refusal.NotFound, 404
    );

    public static void answer(Context context, Object body) {
        context.header("Cache-Control", "no-store").contentType("application/json").result(GSON.toJson(body));
    }

    public static <T> Optional<T> read(Context context, Class<T> type) {
        try {
            return Optional.ofNullable(GSON.fromJson(context.body(), type));
        } catch (JsonParseException e) {
            return Optional.empty();
        }
    }

    public static void attempt(Context context, Runnable request) {
        try {
            request.run();
            context.status(204);
        } catch (RefusedException e) {
            refuse(context, STATUSES.getOrDefault(e.refusal(), 409), RefusalText.of(e.refusal()));
        }
    }

    public static void refuse(Context context, int status, String error) {
        answer(context.status(status), Map.of("error", error));
    }
}
