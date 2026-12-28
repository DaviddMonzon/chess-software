package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.ResignMatchUseCase;

public class ResignEndPoint implements SignedInHandler {
    private final ResignMatchUseCase resignMatch;

    public ResignEndPoint(ResignMatchUseCase resignMatch) {
        this.resignMatch = resignMatch;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.attempt(context, () -> resignMatch.execute(session.token(), context.pathParam("id")));
    }
}
