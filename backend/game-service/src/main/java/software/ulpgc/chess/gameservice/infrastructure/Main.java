package software.ulpgc.chess.gameservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.gameservice.architecture.ports.GameStore;
import software.ulpgc.chess.gameservice.architecture.usecases.CreateGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.ResignGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveGameUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrievePositionsUseCase;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveScoresheetUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.InternalEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.CreateGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.MakeMoveEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.ResignGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrieveGameEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrievePositionsEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints.RetrieveScoresheetEndPoint;
import software.ulpgc.chess.gameservice.infrastructure.adapters.persistence.PostgresGameStore;

import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        Settings settings = new Settings(System.getenv());
        String serviceKey = settings.serviceKey();
        GameStore store = new PostgresGameStore(settings.database());
        Javalin.create(config -> init(config, store, serviceKey)).start(settings.port());
    }

    static void init(JavalinConfig config, GameStore store, String serviceKey) {
        config.routes.post("/v1/games", new InternalEndPoint(serviceKey, new CreateGameEndPoint(new CreateGameUseCase(store))));
        config.routes.get("/v1/games/{id}", new RetrieveGameEndPoint(new RetrieveGameUseCase(store)));
        config.routes.get("/v1/games/{id}/positions", new RetrievePositionsEndPoint(new RetrievePositionsUseCase(store)));
        config.routes.get("/v1/games/{id}/scoresheet", new InternalEndPoint(serviceKey, new RetrieveScoresheetEndPoint(new RetrieveScoresheetUseCase(store))));
        config.routes.post("/v1/games/{id}/moves", new InternalEndPoint(serviceKey, new MakeMoveEndPoint(new MakeMoveUseCase(store))));
        config.routes.post("/v1/games/{id}/resignation", new InternalEndPoint(serviceKey, new ResignGameEndPoint(new ResignGameUseCase(store))));
        ErrorResponses.registerIn(config);
    }
}
