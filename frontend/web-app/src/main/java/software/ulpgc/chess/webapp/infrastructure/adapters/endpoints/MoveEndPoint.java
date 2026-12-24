package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.Optional;

public class MoveEndPoint implements SignedInHandler {
    private final MatchGateway matches;

    public MoveEndPoint(MatchGateway matches) {
        this.matches = matches;
    }

    @Override
    public void handle(Context context, Session session) {
        MoveRequest body = Json.read(context, MoveRequest.class);
        Move move = new Move(body.from(), body.to(), Optional.ofNullable(body.promotion()));
        Json.attempt(context, () -> matches.move(session.token(), context.pathParam("id"), move));
    }

    private record MoveRequest(String from, String to, String promotion) {
    }
}
