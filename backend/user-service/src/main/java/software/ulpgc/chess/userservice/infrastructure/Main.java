package software.ulpgc.chess.userservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.userservice.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;
import software.ulpgc.chess.userservice.architecture.usecases.DeleteUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RetrieveUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.UpdateUserUseCase;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.AuthenticatedEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.DeleteUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RegisterUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RetrieveCurrentUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RetrieveUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.UpdateUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.gateways.HttpPlayerGateway;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.PostgresUserStore;

import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {
        Settings settings = new Settings(System.getenv());
        UserStore store = new PostgresUserStore(settings.database());
        PlayerGateway players = new HttpPlayerGateway(settings.playerServiceUrl(), settings.serviceKey());
        AuthenticationGateway authentication = new HttpAuthenticationGateway(settings.authenticationServiceUrl());
        Javalin.create(config -> init(config, store, players, authentication)).start(settings.port());
    }

    static void init(JavalinConfig config, UserStore store, PlayerGateway players, AuthenticationGateway authentication) {
        config.routes.post("/v1/users", new AuthenticatedEndPoint(authentication, new RegisterUserEndPoint(new RegisterUserUseCase(store, players))));
        config.routes.get("/v1/users/current", new AuthenticatedEndPoint(authentication, new RetrieveCurrentUserEndPoint(new RetrieveUserUseCase(store))));
        config.routes.get("/v1/users/{nickname}", new RetrieveUserEndPoint(new RetrieveUserUseCase(store)));
        config.routes.put("/v1/users/current", new AuthenticatedEndPoint(authentication, new UpdateUserEndPoint(new UpdateUserUseCase(store))));
        config.routes.delete("/v1/users/current", new AuthenticatedEndPoint(authentication, new DeleteUserEndPoint(new DeleteUserUseCase(store))));
        ErrorResponses.registerIn(config);
    }
}
