package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.dtos.PlayerDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ResignMatchEndPoint implements Handler {
    private final ResignMatchUseCase useCase;

    public ResignMatchEndPoint(ResignMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("status", useCase.execute(context.pathParam("id"), playerOf(context)))));
    }

    private static String playerOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), PlayerDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing player"))
                .toPlayer();
    }
}
