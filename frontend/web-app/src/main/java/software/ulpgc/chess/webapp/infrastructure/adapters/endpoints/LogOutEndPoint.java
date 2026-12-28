package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.LogOutUseCase;

public class LogOutEndPoint implements SignedInHandler {
    private final LogOutUseCase logOut;

    public LogOutEndPoint(LogOutUseCase logOut) {
        this.logOut = logOut;
    }

    @Override
    public void handle(Context context, Session session) {
        logOut.execute(session.token());
        SessionCookie.end(context);
        context.redirect("/login", HttpStatus.SEE_OTHER);
    }
}
