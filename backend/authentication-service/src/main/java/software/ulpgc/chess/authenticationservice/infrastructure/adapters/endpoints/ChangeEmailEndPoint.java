package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.model.Account;
import software.ulpgc.chess.authenticationservice.architecture.usecases.ChangeEmailUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.EmailChangeDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ChangeEmailEndPoint implements Handler {
    private final ChangeEmailUseCase useCase;

    public ChangeEmailEndPoint(ChangeEmailUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String token = BearerToken.of(context.header("Authorization"));
        EmailChangeDto change = emailChangeOf(context);
        Account account = useCase.execute(token, change.requiredPassword(), change.requiredEmail());
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("nickname", account.nickname(), "email", account.email())));
    }

    private static EmailChangeDto emailChangeOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), EmailChangeDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing email change"));
    }
}
