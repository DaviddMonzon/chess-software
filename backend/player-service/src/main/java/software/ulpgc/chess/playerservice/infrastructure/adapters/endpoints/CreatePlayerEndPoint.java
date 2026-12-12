package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.playerservice.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.NewPlayerDto;
import software.ulpgc.chess.playerservice.infrastructure.adapters.dtos.PlayerDto;

import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreatePlayerEndPoint implements Handler {
    private final CreatePlayerUseCase useCase;

    public CreatePlayerEndPoint(CreatePlayerUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        NewPlayerDto newPlayer = newPlayerOf(context);
        PlayerDto player = PlayerDto.of(useCase.execute(newPlayer.toNickname(), newPlayer.toSkillLevel()));
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(player));
    }

    private static NewPlayerDto newPlayerOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), NewPlayerDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing player"));
    }
}
