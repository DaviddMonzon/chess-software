package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.dtos.MoveDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class MakeMoveEndPoint implements Handler {
    private final MakeMoveUseCase useCase;

    public MakeMoveEndPoint(MakeMoveUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("status", useCase.execute(context.pathParam("id"), moveOf(context)))));
    }

    private static Move moveOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), MoveDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing move"))
                .toMove();
    }
}
