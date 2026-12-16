package software.ulpgc.chess.userservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.userservice.architecture.usecases.RetrieveUserUseCase;
import software.ulpgc.chess.userservice.infrastructure.adapters.dtos.UserDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveCurrentUserEndPoint implements Handler {
    private final RetrieveUserUseCase useCase;

    public RetrieveCurrentUserEndPoint(RetrieveUserUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(UserDto.of(useCase.execute(AuthenticatedEndPoint.nicknameOf(context)))));
    }
}
