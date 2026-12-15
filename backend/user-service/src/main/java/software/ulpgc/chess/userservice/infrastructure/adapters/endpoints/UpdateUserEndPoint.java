package software.ulpgc.chess.userservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.usecases.UpdateUserUseCase;
import software.ulpgc.chess.userservice.infrastructure.adapters.dtos.UserDto;

import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class UpdateUserEndPoint implements Handler {
    private final UpdateUserUseCase useCase;

    public UpdateUserEndPoint(UpdateUserUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(UserDto.of(useCase.execute(userOf(context)))));
    }

    private static User userOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), UserDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing user"))
                .withNickname(AuthenticatedEndPoint.nicknameOf(context))
                .toUser();
    }
}
