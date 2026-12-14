package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.dtos.MoveDto;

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
        MoveDto move = moveOf(context);
        String status = useCase.execute(context.pathParam("id"), AuthenticatedEndPoint.nicknameOf(context), move.toMove());
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("status", status)));
    }

    private static MoveDto moveOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), MoveDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing move"));
    }
}
