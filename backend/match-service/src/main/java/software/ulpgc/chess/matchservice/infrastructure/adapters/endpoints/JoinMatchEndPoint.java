package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.dtos.PlayerDto;

import java.util.Optional;

public class JoinMatchEndPoint implements Handler {
    private final JoinMatchUseCase useCase;

    public JoinMatchEndPoint(JoinMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        useCase.execute(context.pathParam("id"), playerOf(context));
        context.status(204);
    }

    private static String playerOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), PlayerDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing player"))
                .toPlayer();
    }
}
