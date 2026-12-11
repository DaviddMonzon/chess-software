package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.PlayerDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrievePlayerEndPoint implements Handler {
    private final RetrievePlayerUseCase useCase;

    public RetrievePlayerEndPoint(RetrievePlayerUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(PlayerDto.of(useCase.execute(context.pathParam("nickname")))));
    }
}
