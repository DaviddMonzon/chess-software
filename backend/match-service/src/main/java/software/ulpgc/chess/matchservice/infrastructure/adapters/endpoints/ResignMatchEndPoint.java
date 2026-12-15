package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.ResignMatchUseCase;

import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class ResignMatchEndPoint implements Handler {
    private final ResignMatchUseCase useCase;

    public ResignMatchEndPoint(ResignMatchUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String status = useCase.execute(context.pathParam("id"), AuthenticatedEndPoint.nicknameOf(context));
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("status", status)));
    }
}
