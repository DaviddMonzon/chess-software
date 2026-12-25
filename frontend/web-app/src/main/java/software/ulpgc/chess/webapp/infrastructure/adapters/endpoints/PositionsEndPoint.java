package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class PositionsEndPoint implements SignedInHandler {
    private final MatchGateway matches;
    private final GameGateway games;

    public PositionsEndPoint(MatchGateway matches, GameGateway games) {
        this.matches = matches;
        this.games = games;
    }

    @Override
    public void handle(Context context, Session session) {
        String gameId = matches.byId(context.pathParam("id")).orElseThrow(NotFoundResponse::new).gameId();
        Json.answer(context, games.positionsOf(gameId));
    }
}
