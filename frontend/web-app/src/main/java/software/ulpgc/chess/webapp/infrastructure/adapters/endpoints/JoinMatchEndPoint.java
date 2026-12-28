package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.JoinMatchUseCase;

public class JoinMatchEndPoint implements SignedInHandler {
    private final JoinMatchUseCase joinMatch;

    public JoinMatchEndPoint(JoinMatchUseCase joinMatch) {
        this.joinMatch = joinMatch;
    }

    @Override
    public void handle(Context context, Session session) {
        joinMatch.execute(session.token(), context.pathParam("id"));
        context.redirect("/matches/" + context.pathParam("id"), HttpStatus.SEE_OTHER);
    }
}
