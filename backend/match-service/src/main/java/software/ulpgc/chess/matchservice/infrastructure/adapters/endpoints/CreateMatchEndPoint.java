package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.CreateMatchUseCase;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateMatchEndPoint implements Handler {
    private final CreateMatchUseCase useCase;

    public CreateMatchEndPoint(CreateMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", useCase.execute(AuthenticatedEndPoint.nicknameOf(context)))));
    }
}
