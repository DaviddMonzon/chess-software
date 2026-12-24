package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

public class JoinMatchEndPoint implements SignedInHandler {
    private final MatchGateway matches;

    public JoinMatchEndPoint(MatchGateway matches) {
        this.matches = matches;
    }

    @Override
    public void handle(Context context, Session session) {
        try {
            matches.join(session.token(), context.pathParam("id"));
            context.redirect("/matches/" + context.pathParam("id"), HttpStatus.SEE_OTHER);
        } catch (RefusedException e) {
            if (e.refusal() != Refusal.MATCH_FULL) throw e;
            context.redirect("/rooms", HttpStatus.SEE_OTHER);
        }
    }
}
