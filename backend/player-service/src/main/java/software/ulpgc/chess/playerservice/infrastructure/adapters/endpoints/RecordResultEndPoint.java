package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.playerservice.architecture.domain.RatedGame;
import software.ulpgc.chess.playerservice.architecture.usecases.RecordResultUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.PlayerDto;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.ResultDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RecordResultEndPoint implements Handler {
    private final RecordResultUseCase useCase;

    public RecordResultEndPoint(RecordResultUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        ResultDto result = resultOf(context);
        RatedGame game = useCase.execute(result.toWhite(), result.toBlack(), result.toGameResult());
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("white", PlayerDto.of(game.updatedWhite()), "black", PlayerDto.of(game.updatedBlack()))));
    }

    private static ResultDto resultOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), ResultDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing result"));
    }
}
