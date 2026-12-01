package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveGameUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.dtos.GameDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public record RetrieveGameEndPoint(RetrieveGameUseCase useCase) implements Handler {
    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(GameDto.of(useCase.execute(context.pathParam("id")))));
    }
}
