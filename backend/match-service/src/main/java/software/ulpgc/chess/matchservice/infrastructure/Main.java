package software.ulpgc.chess.matchservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.router.EndpointNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.AwaitingOpponentException;
import software.ulpgc.chess.matchservice.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.GameOverException;
import software.ulpgc.chess.matchservice.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchCompletion;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchFullException;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchNotFoundException;
import software.ulpgc.chess.matchservice.architecture.usecases.NotAPlayerException;
import software.ulpgc.chess.matchservice.architecture.usecases.NotYourTurnException;
import software.ulpgc.chess.matchservice.architecture.usecases.OwnMatchException;
import software.ulpgc.chess.matchservice.architecture.usecases.PlayerNotFoundException;
import software.ulpgc.chess.matchservice.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveMatchHistoryUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveScoresheetUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.RetrieveWaitingMatchesUseCase;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.AuthenticatedEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.CreateMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.JoinMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.MakeMoveEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.ResignMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveMatchEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveMatchHistoryEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveScoresheetEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints.RetrieveWaitingMatchesEndPoint;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpGameGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpPlayerGateway;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.InvalidSessionException;
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.PostgresMatchStore;

import javax.sql.DataSource;
import java.io.UncheckedIOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    static void main() throws SQLException {
        MatchStore store = new PostgresMatchStore(database("matches"));
        String serviceKey = serviceKey();
        GameGateway games = new HttpGameGateway(setting("GAME_SERVICE_URL", "http://localhost:8080"), serviceKey);
        PlayerGateway players = new HttpPlayerGateway(setting("PLAYER_SERVICE_URL", "http://localhost:8084"), serviceKey);
        HttpAuthenticationGateway authentication = new HttpAuthenticationGateway(setting("AUTHENTICATION_SERVICE_URL", "http://localhost:8083"));
        Javalin.create(config -> init(config, store, games, players, authentication)).start(Integer.parseInt(setting("PORT", "8081")));
    }

    private static String serviceKey() {
        if (!System.getenv().containsKey("SERVICE_KEY")) LOGGER.warn("SERVICE_KEY is not set: using the default key, which must not be used in production");
        return setting("SERVICE_KEY", "local-service-key");
    }

    private static String setting(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }

    private static DataSource database(String name) {
        PGSimpleDataSource database = new PGSimpleDataSource();
        database.setURL(setting("DATABASE_URL", "jdbc:postgresql://localhost:5432/" + name));
        database.setUser(setting("DATABASE_USER", name));
        database.setPassword(Optional.ofNullable(System.getenv("DATABASE_PASSWORD")).orElseThrow(() -> new IllegalStateException("DATABASE_PASSWORD is not set")));
        return database;
    }

    static void init(JavalinConfig config, MatchStore store, GameGateway games, PlayerGateway players, HttpAuthenticationGateway authentication) {
        MatchCompletion completion = new MatchCompletion(store, players);
        config.routes.post("/v1/matches", new AuthenticatedEndPoint(authentication, new CreateMatchEndPoint(new CreateMatchUseCase(store, games, players))));
        config.routes.get("/v1/matches/waiting", new RetrieveWaitingMatchesEndPoint(new RetrieveWaitingMatchesUseCase(store)));
        config.routes.get("/v1/matches/{id}", new RetrieveMatchEndPoint(new RetrieveMatchUseCase(store, games, completion)));
        config.routes.get("/v1/matches/{id}/scoresheet", new RetrieveScoresheetEndPoint(new RetrieveScoresheetUseCase(store, games)));
        config.routes.post("/v1/matches/{id}/join", new AuthenticatedEndPoint(authentication, new JoinMatchEndPoint(new JoinMatchUseCase(store, players))));
        config.routes.post("/v1/matches/{id}/moves", new AuthenticatedEndPoint(authentication, new MakeMoveEndPoint(new MakeMoveUseCase(store, games, completion))));
        config.routes.post("/v1/matches/{id}/resignation", new AuthenticatedEndPoint(authentication, new ResignMatchEndPoint(new ResignMatchUseCase(store, games, completion))));
        config.routes.get("/v1/players/{nickname}/matches", new RetrieveMatchHistoryEndPoint(new RetrieveMatchHistoryUseCase(store)));
        handleErrors(config);
    }

    private static void handleErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(InvalidSessionException.class, (exception, context) -> error(context, 401, exception.getMessage()));
        config.routes.exception(NotAPlayerException.class, (exception, context) -> error(context, 403, exception.getMessage()));
        config.routes.exception(MatchNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(PlayerNotFoundException.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(EndpointNotFound.class, (exception, context) -> error(context, 404, exception.getMessage()));
        config.routes.exception(MatchFullException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(OwnMatchException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(AwaitingOpponentException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(NotYourTurnException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(GameOverException.class, (exception, context) -> error(context, 409, exception.getMessage()));
        config.routes.exception(UncheckedIOException.class, (exception, context) -> error(context, 503, exception.getMessage()));
        config.routes.exception(Exception.class, Main::unexpectedError);
    }

    private static void unexpectedError(Exception exception, Context context) {
        LOGGER.error("Unexpected error", exception);
        error(context, 500, "Internal server error");
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
