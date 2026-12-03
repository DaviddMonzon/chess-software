package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.dtos.PlayerDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateMatchEndPoint implements Handler {
    private final CreateMatchUseCase useCase;

    public CreateMatchEndPoint(CreateMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", useCase.execute(playerOf(context)))));
    }

    private static String playerOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), PlayerDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing player"))
                .toPlayer();
    }
}
