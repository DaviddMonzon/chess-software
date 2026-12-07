package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.AccountDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateAccountEndPoint implements Handler {
    private final CreateAccountUseCase useCase;

    public CreateAccountEndPoint(CreateAccountUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        AccountDto account = accountOf(context);
        useCase.execute(account.requiredNickname(), account.requiredEmail(), account.toPassword());
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("nickname", account.nickname(), "email", account.email())));
    }

    private static AccountDto accountOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), AccountDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing account"));
    }
}
