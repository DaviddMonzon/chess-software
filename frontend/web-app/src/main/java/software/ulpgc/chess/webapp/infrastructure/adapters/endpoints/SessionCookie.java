package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Cookie;
import io.javalin.http.SameSite;

import java.util.Optional;

public class SessionCookie {
    private static final String NAME = "session";
    private static final int MAX_AGE = 60 * 60 * 24 * 30;

    public static Optional<String> tokenOf(Context context) {
        return Optional.ofNullable(context.cookie(NAME)).filter(token -> !token.isBlank());
    }

    public static void start(Context context, String token) {
        context.cookie(new Cookie(NAME, token, "/", MAX_AGE, false, true, null, SameSite.LAX));
    }

    public static void end(Context context) {
        context.removeCookie(NAME, "/");
    }
}
