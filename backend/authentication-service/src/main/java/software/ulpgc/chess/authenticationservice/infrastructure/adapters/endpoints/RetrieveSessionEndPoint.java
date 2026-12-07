package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.RetrieveSessionUseCase;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveSessionEndPoint implements Handler {
    private final RetrieveSessionUseCase useCase;

    public RetrieveSessionEndPoint(RetrieveSessionUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("nickname", useCase.execute(BearerToken.of(context.header("Authorization"))).nickname())));
    }
}
