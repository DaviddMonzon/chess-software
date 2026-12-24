package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public class LogOutEndPoint implements SignedInHandler {
    private final AuthenticationGateway authentication;

    public LogOutEndPoint(AuthenticationGateway authentication) {
        this.authentication = authentication;
    }

    @Override
    public void handle(Context context, Session session) {
        authentication.logOut(session.token());
        SessionCookie.end(context);
        context.redirect("/login", HttpStatus.SEE_OTHER);
    }
}
