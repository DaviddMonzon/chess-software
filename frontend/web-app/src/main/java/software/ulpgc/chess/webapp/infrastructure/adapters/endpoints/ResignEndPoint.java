package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class ResignEndPoint implements SignedInHandler {
    private final MatchGateway matches;

    public ResignEndPoint(MatchGateway matches) {
        this.matches = matches;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.attempt(context, () -> matches.resign(session.token(), context.pathParam("id")));
    }
}
