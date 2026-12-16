package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.RetrieveSessionUseCase;

public class AuthenticatedEndPoint implements Handler {
    private final RetrieveSessionUseCase sessions;
    private final Handler endPoint;

    public AuthenticatedEndPoint(RetrieveSessionUseCase sessions, Handler endPoint) {
        this.sessions = sessions;
        this.endPoint = endPoint;
    }

    @Override
    public void handle(Context context) throws Exception {
        sessions.execute(BearerToken.of(context.header("Authorization")));
        endPoint.handle(context);
    }
}
