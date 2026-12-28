package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveScoresheetUseCase;

public class ScoresheetEndPoint implements SignedInHandler {
    private final RetrieveMatchUseCase retrieveMatch;
    private final RetrieveScoresheetUseCase retrieveScoresheet;

    public ScoresheetEndPoint(RetrieveMatchUseCase retrieveMatch, RetrieveScoresheetUseCase retrieveScoresheet) {
        this.retrieveMatch = retrieveMatch;
        this.retrieveScoresheet = retrieveScoresheet;
    }

    @Override
    public void handle(Context context, Session session) {
        Match match = retrieveMatch.execute(context.pathParam("id")).orElseThrow(NotFoundResponse::new);
        if (context.queryParam("download") != null) context.header("Content-Disposition", "attachment; filename=\"partida-" + match.room() + ".pgn\"");
        context.contentType("application/x-chess-pgn; charset=utf-8").result(retrieveScoresheet.execute(match.id()));
    }
}
