package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class ScoresheetEndPoint implements SignedInHandler {
    private final MatchGateway matches;

    public ScoresheetEndPoint(MatchGateway matches) {
        this.matches = matches;
    }

    @Override
    public void handle(Context context, Session session) {
        Match match = matches.byId(context.pathParam("id")).orElseThrow(NotFoundResponse::new);
        if (context.queryParam("download") != null) context.header("Content-Disposition", "attachment; filename=\"partida-" + match.room() + ".pgn\"");
        context.contentType("application/x-chess-pgn; charset=utf-8").result(matches.scoresheetOf(match.id()));
    }
}
