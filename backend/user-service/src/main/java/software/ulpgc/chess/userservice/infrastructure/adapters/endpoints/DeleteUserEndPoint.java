package software.ulpgc.chess.userservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.userservice.architecture.usecases.DeleteUserUseCase;

public class DeleteUserEndPoint implements Handler {
    private final DeleteUserUseCase useCase;

    public DeleteUserEndPoint(DeleteUserUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(AuthenticatedEndPoint.nicknameOf(context));
        context.status(204);
    }
}
