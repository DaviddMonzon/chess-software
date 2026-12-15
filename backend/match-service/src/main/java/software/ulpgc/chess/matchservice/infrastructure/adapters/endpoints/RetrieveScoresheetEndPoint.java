package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveScoresheetUseCase;

public class RetrieveScoresheetEndPoint implements Handler {
    private final RetrieveScoresheetUseCase useCase;

    public RetrieveScoresheetEndPoint(RetrieveScoresheetUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType("application/x-chess-pgn")
                .header("Content-Disposition", "attachment; filename=\"match-" + context.pathParam("id") + ".pgn\"")
                .result(useCase.execute(context.pathParam("id")));
    }
}
