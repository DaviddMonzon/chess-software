package software.ulpgc.chess.playerservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.playerservice.architecture.ports.PlayerStore;
import software.ulpgc.chess.playerservice.architecture.usecases.CreatePlayerUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.RecordResultUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.playerservice.architecture.usecases.RetrieveRankingUseCase;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.InternalEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.CreatePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RecordResultEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RetrievePlayerEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints.RetrieveRankingEndPoint;
import software.ulpgc.chess.playerservice.infrastructure.adapters.persistence.PostgresPlayerStore;

import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        Settings settings = new Settings(System.getenv());
        String serviceKey = settings.serviceKey();
        PlayerStore store = new PostgresPlayerStore(settings.database());
        Javalin.create(config -> init(config, store, serviceKey)).start(settings.port());
    }

    static void init(JavalinConfig config, PlayerStore store, String serviceKey) {
        config.routes.post("/v1/players", new InternalEndPoint(serviceKey, new CreatePlayerEndPoint(new CreatePlayerUseCase(store))));
        config.routes.get("/v1/players", new RetrieveRankingEndPoint(new RetrieveRankingUseCase(store)));
        config.routes.get("/v1/players/{nickname}", new RetrievePlayerEndPoint(new RetrievePlayerUseCase(store)));
        config.routes.post("/v1/results", new InternalEndPoint(serviceKey, new RecordResultEndPoint(new RecordResultUseCase(store))));
        ErrorResponses.registerIn(config);
    }
}
