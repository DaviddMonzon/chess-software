package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.ExportToLichessUseCase;

import java.util.Map;

public class LichessEndPoint implements SignedInHandler {
    private final ExportToLichessUseCase exportToLichess;

    public LichessEndPoint(ExportToLichessUseCase exportToLichess) {
        this.exportToLichess = exportToLichess;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.answer(context, Map.of("url", exportToLichess.execute(context.pathParam("id"))));
    }
}
