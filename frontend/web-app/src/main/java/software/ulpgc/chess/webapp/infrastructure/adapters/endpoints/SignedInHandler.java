package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;

public interface SignedInHandler {
    void handle(Context context, Session session) throws Exception;
}
