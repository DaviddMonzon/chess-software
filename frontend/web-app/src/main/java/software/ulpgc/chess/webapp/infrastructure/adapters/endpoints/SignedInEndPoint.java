package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

import java.util.Optional;

public class SignedInEndPoint implements Handler {
    public static final String SESSION = "session";
    private final AuthenticationGateway authentication;
    private final SignedInHandler handler;

    public SignedInEndPoint(AuthenticationGateway authentication, SignedInHandler handler) {
        this.authentication = authentication;
        this.handler = handler;
    }

    @Override
    public void handle(Context context) throws Exception {
        Optional<Session> session = SessionCookie.tokenOf(context).flatMap(token -> authentication.nicknameOf(token).map(nickname -> new Session(token, nickname)));
        if (session.isPresent()) serve(context, session.get());
        else leave(context);
    }

    private void serve(Context context, Session session) throws Exception {
        context.attribute(SESSION, session);
        handler.handle(context, session);
    }

    private static void leave(Context context) {
        SessionCookie.end(context);
        if (context.header("Accept") != null && context.header("Accept").contains("application/json")) context.status(HttpStatus.UNAUTHORIZED);
        else context.redirect("/login", HttpStatus.SEE_OTHER);
    }
}
