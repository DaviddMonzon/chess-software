package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.usecases.LogInUseCase;
import software.ulpgc.chess.authenticationservice.infrastructure.adapters.dtos.CredentialsDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class LogInEndPoint implements Handler {
    private final LogInUseCase useCase;

    public LogInEndPoint(LogInUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        CredentialsDto credentials = credentialsOf(context);
        Session session = useCase.execute(credentials.requiredLogin(), credentials.requiredPassword());
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("token", session.token())));
    }

    private static CredentialsDto credentialsOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), CredentialsDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing credentials"));
    }
}
