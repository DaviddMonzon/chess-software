package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogOutUseCase;

public class LogOutEndPoint implements Handler {
    private final LogOutUseCase useCase;

    public LogOutEndPoint(LogOutUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(BearerToken.of(context.header("Authorization")));
        context.status(204);
    }
}
