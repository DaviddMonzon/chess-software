package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangePasswordUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.PasswordChangeDto;

import java.util.Optional;

public class ChangePasswordEndPoint implements Handler {
    private final ChangePasswordUseCase useCase;

    public ChangePasswordEndPoint(ChangePasswordUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String token = BearerToken.of(context.header("Authorization"));
        PasswordChangeDto change = passwordChangeOf(context);
        useCase.execute(token, change.requiredCurrentPassword(), change.toNewPassword());
        context.status(204);
    }

    private static PasswordChangeDto passwordChangeOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), PasswordChangeDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing password change"));
    }
}
