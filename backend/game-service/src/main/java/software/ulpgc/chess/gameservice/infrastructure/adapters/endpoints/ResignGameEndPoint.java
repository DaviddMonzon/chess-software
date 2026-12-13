package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.usecases.ResignGameUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.dtos.ResignationDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ResignGameEndPoint implements Handler {
    private final ResignGameUseCase useCase;

    public ResignGameEndPoint(ResignGameUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("status", useCase.execute(context.pathParam("id"), colorOf(context)))));
    }

    private static Color colorOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), ResignationDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing color"))
                .toColor();
    }
}
