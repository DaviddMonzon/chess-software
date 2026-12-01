package software.ulpgc.chess.gameservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;
import software.ulpgc.chess.gameservice.architecture.usecases.CreateGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.GameNotFoundException;
import software.ulpgc.chess.gameservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveGameUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.CreateGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.MakeMoveEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrieveGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.SqliteGameStore;

import java.io.File;
import java.sql.SQLException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        GameStore store = new SqliteGameStore(new File("games.db"));
        Javalin.create(config -> init(config, store)).start(8080);
    }

    private static void init(JavalinConfig config, GameStore store) {
        config.routes.post("/games", new CreateGameEndPoint(new CreateGameUseCase(store)));
        config.routes.get("/games/{id}", new RetrieveGameEndPoint(new RetrieveGameUseCase(store)));
        config.routes.post("/games/{id}/moves", new MakeMoveEndPoint(new MakeMoveUseCase(store)));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(GameNotFoundException.class, (exception, context) -> error(context, 404, "Game not found"));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
