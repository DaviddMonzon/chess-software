package software.ulpgc.chess.matchservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.usecases.AwaitingOpponentException;
import software.ulpgc.chess.matchservice.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.GameOverException;
import software.ulpgc.chess.matchservice.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchFullException;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchNotFoundException;
import software.ulpgc.chess.matchservice.architecture.usecases.NotAPlayerException;
import software.ulpgc.chess.matchservice.architecture.usecases.NotYourTurnException;
import software.ulpgc.chess.matchservice.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveMatchHistoryUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveWaitingMatchesUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.CreateMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.JoinMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.MakeMoveEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.ResignMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveMatchHistoryEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveWaitingMatchesEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpGameGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.SqliteMatchStore;

import java.io.File;
import java.io.UncheckedIOException;
import java.sql.SQLException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        MatchStore store = new SqliteMatchStore(new File("matches.db"));
        GameGateway gateway = new HttpGameGateway(System.getenv().getOrDefault("GAME_SERVICE_URL", "http://localhost:8080"));
        Javalin.create(config -> init(config, store, gateway)).start(port());
    }

    private static int port() {
        return Integer.parseInt(System.getenv().getOrDefault("PORT", "8081"));
    }

    private static void init(JavalinConfig config, MatchStore store, GameGateway gateway) {
        config.routes.post("/v1/matches", new CreateMatchEndPoint(new CreateMatchUseCase(store, gateway)));
        config.routes.get("/v1/matches/waiting", new RetrieveWaitingMatchesEndPoint(new RetrieveWaitingMatchesUseCase(store)));
        config.routes.get("/v1/matches/{id}", new RetrieveMatchEndPoint(new RetrieveMatchUseCase(store)));
        config.routes.post("/v1/matches/{id}/join", new JoinMatchEndPoint(new JoinMatchUseCase(store)));
        config.routes.post("/v1/matches/{id}/moves", new MakeMoveEndPoint(new MakeMoveUseCase(store, gateway)));
        config.routes.post("/v1/matches/{id}/resignation", new ResignMatchEndPoint(new ResignMatchUseCase(store, gateway)));
        config.routes.get("/v1/players/{nickname}/matches", new RetrieveMatchHistoryEndPoint(new RetrieveMatchHistoryUseCase(store)));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(NotAPlayerException.class, (exception, context) -> error(context, 403, exception.getMessage()));
        config.routes.exception(MatchNotFoundException.class, (exception, context) -> error(context, 404, "Match not found"));
        config.routes.exception(MatchFullException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(AwaitingOpponentException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(NotYourTurnException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(GameOverException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(UncheckedIOException.class, (exception, context) -> error(context, 503, "Game service unavailable"));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
