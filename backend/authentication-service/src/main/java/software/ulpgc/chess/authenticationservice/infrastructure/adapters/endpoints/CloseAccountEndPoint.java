package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.AccountClosureDto;

import java.util.Optional;

public class CloseAccountEndPoint implements Handler {
    private final CloseAccountUseCase useCase;

    public CloseAccountEndPoint(CloseAccountUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String token = BearerToken.of(context.header("Authorization"));
        useCase.execute(token, accountClosureOf(context).requiredPassword());
        context.status(204);
    }

    private static AccountClosureDto accountClosureOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), AccountClosureDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing password"));
    }
}
