package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.usecases.CreateGameUseCase;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateGameEndPoint implements Handler {
    private final CreateGameUseCase useCase;

    public CreateGameEndPoint(CreateGameUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", useCase.execute())));
    }
}
