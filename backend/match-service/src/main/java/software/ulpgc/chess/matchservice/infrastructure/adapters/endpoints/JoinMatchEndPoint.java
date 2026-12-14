package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.JoinMatchUseCase;

public class JoinMatchEndPoint implements Handler {
    private final JoinMatchUseCase useCase;

    public JoinMatchEndPoint(JoinMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(context.pathParam("id"), AuthenticatedEndPoint.nicknameOf(context));
        context.status(204);
    }
}
