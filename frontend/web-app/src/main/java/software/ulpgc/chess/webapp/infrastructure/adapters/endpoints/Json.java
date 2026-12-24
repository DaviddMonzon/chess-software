package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RefusalText;

import java.util.Map;

public class Json {
    private static final Gson GSON = new Gson();

    public static void answer(Context context, Object body) {
        context.header("Cache-Control", "no-store").contentType("application/json").result(GSON.toJson(body));
    }

    public static <T> T read(Context context, Class<T> type) {
        return GSON.fromJson(context.body(), type);
    }

    public static void attempt(Context context, Runnable request) {
        try {
            request.run();
            context.status(204);
        } catch (RefusedException e) {
            answer(context.status(statusOf(e.refusal())), Map.of("error", RefusalText.of(e.refusal())));
        }
    }

    private static int statusOf(Refusal refusal) {
        return refusal == Refusal.INVALID_SESSION ? 401 : 409;
    }
}
