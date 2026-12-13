package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveWaitingMatchesUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.dtos.MatchDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveWaitingMatchesEndPoint implements Handler {
    private final RetrieveWaitingMatchesUseCase useCase;

    public RetrieveWaitingMatchesEndPoint(RetrieveWaitingMatchesUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute().stream().map(MatchDto::of).toList()));
    }
}
