package software.ulpgc.chess.playerservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.chess.playerservice.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.PlayerAlreadyExistsException;
import software.ulpgc.chess.playerservice.architecture.usecases.PlayerNotFoundException;
import software.ulpgc.chess.playerservice.architecture.usecases.RecordResultUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.ResultAlreadyRecordedException;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.InternalEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.InvalidServiceKeyException;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.CreatePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RecordResultEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RetrievePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.SqlitePlayerStore;

import java.io.File;
import java.sql.SQLException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        PlayerStore store = new SqlitePlayerStore(new File("players.db"));
        Javalin.create(config -> init(config, store, setting("SERVICE_KEY", "local-service-key"))).start(Integer.parseInt(setting("PORT", "8084")));
    }

    private static String setting(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }

    private static void init(JavalinConfig config, PlayerStore store, String serviceKey) {
        config.routes.post("/v1/players", new InternalEndPoint(serviceKey, new CreatePlayerEndPoint(new CreatePlayerUseCase(store))));
        config.routes.get("/v1/players/{nickname}", new RetrievePlayerEndPoint(new RetrievePlayerUseCase(store)));
        config.routes.post("/v1/results", new InternalEndPoint(serviceKey, new RecordResultEndPoint(new RecordResultUseCase(store))));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(InvalidServiceKeyException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(PlayerNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(PlayerAlreadyExistsException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(ResultAlreadyRecordedException.class, (exception, context) -> error(context, 409, exception.getMessage()));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
