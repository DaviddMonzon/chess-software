package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePositionsUseCase;

public class PositionsEndPoint implements SignedInHandler {
    private final RetrievePositionsUseCase retrievePositions;

    public PositionsEndPoint(RetrievePositionsUseCase retrievePositions) {
        this.retrievePositions = retrievePositions;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.answer(context, retrievePositions.execute(context.pathParam("id")).orElseThrow(NotFoundResponse::new));
    }
}
