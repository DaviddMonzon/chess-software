package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrievePositionsUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.dtos.PositionDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrievePositionsEndPoint implements Handler {
    private final RetrievePositionsUseCase useCase;

    public RetrievePositionsEndPoint(RetrievePositionsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute(context.pathParam("id")).stream().map(PositionDto::of).toList()));
    }
}
