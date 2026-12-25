package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.LichessGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

import java.util.Map;

public class LichessEndPoint implements SignedInHandler {
    private final MatchGateway matches;
    private final LichessGateway lichess;

    public LichessEndPoint(MatchGateway matches, LichessGateway lichess) {
        this.matches = matches;
        this.lichess = lichess;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.answer(context, Map.of("url", lichess.importedUrlOf(matches.scoresheetOf(context.pathParam("id")))));
    }
}
