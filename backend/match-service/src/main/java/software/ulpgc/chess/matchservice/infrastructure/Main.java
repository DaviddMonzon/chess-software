package software.ulpgc.chess.matchservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.matchservice.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.CreateMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchCompletion;
import software.ulpgc.chess.matchservice.architecture.usecases.MatchLocks;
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
import software.ulpgc.chess.matchservice.infrastructure.adapters.persistence.PostgresMatchStore;

import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        Settings settings = new Settings(System.getenv());
        String serviceKey = settings.serviceKey();
        MatchStore store = new PostgresMatchStore(settings.database());
        GameGateway games = new HttpGameGateway(settings.gameServiceUrl(), serviceKey);
        PlayerGateway players = new HttpPlayerGateway(settings.playerServiceUrl(), serviceKey);
        AuthenticationGateway authentication = new HttpAuthenticationGateway(settings.authenticationServiceUrl());
        Javalin.create(config -> init(config, store, games, players, authentication)).start(settings.port());
    }

    static void init(JavalinConfig config, MatchStore store, GameGateway games, PlayerGateway players, AuthenticationGateway authentication) {
        MatchCompletion completion = new MatchCompletion(store, players);
        MatchLocks locks = new MatchLocks();
        config.routes.post("/v1/matches", new AuthenticatedEndPoint(authentication, new CreateMatchEndPoint(new CreateMatchUseCase(store, games, players))));
        config.routes.get("/v1/matches/waiting", new RetrieveWaitingMatchesEndPoint(new RetrieveWaitingMatchesUseCase(store)));
        config.routes.get("/v1/matches/{id}", new RetrieveMatchEndPoint(new RetrieveMatchUseCase(store, games, completion, locks)));
        config.routes.get("/v1/matches/{id}/scoresheet", new RetrieveScoresheetEndPoint(new RetrieveScoresheetUseCase(store, games)));
        config.routes.post("/v1/matches/{id}/join", new AuthenticatedEndPoint(authentication, new JoinMatchEndPoint(new JoinMatchUseCase(store, players, locks))));
        config.routes.post("/v1/matches/{id}/moves", new AuthenticatedEndPoint(authentication, new MakeMoveEndPoint(new MakeMoveUseCase(store, games, completion, locks))));
        config.routes.post("/v1/matches/{id}/resignation", new AuthenticatedEndPoint(authentication, new ResignMatchEndPoint(new ResignMatchUseCase(store, games, completion, locks))));
        config.routes.get("/v1/matches", new RetrieveMatchHistoryEndPoint(new RetrieveMatchHistoryUseCase(store)));
        ErrorResponses.registerIn(config);
    }
}
