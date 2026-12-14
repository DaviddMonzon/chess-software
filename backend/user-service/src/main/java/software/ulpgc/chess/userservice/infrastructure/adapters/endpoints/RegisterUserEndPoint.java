package software.ulpgc.chess.userservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.userservice.architecture.model.User;
import software.ulpgc.chess.userservice.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.chess.userservice.infrastructure.adapters.dtos.SkillLevelDto;
import software.ulpgc.chess.userservice.infrastructure.adapters.dtos.UserDto;

import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RegisterUserEndPoint implements Handler {
    private final RegisterUserUseCase useCase;

    public RegisterUserEndPoint(RegisterUserUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        User user = userOf(context);
        useCase.execute(user, skillLevelOf(context));
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(UserDto.of(user)));
    }

    private static User userOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), UserDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing user"))
                .withNickname(AuthenticatedEndPoint.nicknameOf(context))
                .toUser();
    }

    private static String skillLevelOf(Context context) {
        return new Gson().fromJson(context.body(), SkillLevelDto.class).toSkillLevel();
    }
}
