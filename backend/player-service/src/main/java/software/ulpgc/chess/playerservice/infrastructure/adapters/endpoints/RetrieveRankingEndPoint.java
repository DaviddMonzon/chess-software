package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrieveRankingUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.PlayerDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveRankingEndPoint implements Handler {
    private final RetrieveRankingUseCase useCase;

    public RetrieveRankingEndPoint(RetrieveRankingUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute().stream().map(PlayerDto::of).toList()));
    }
}
