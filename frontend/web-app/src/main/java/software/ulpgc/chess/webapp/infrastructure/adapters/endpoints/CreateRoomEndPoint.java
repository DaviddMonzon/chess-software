package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class CreateRoomEndPoint implements SignedInHandler {
    private final MatchGateway matches;

    public CreateRoomEndPoint(MatchGateway matches) {
        this.matches = matches;
    }

    @Override
    public void handle(Context context, Session session) {
        context.redirect("/matches/" + matches.create(session.token()), HttpStatus.SEE_OTHER);
    }
}
