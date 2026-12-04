package software.ulpgc.chess.userservice.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.userservice.architecture.ports.UserStore;
import software.ulpgc.chess.userservice.architecture.usecases.DeleteUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RegisterUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.RetrieveUserUseCase;
import software.ulpgc.chess.userservice.architecture.usecases.UserNotFoundException;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.DeleteUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RegisterUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.endpoints.RetrieveUserEndPoint;
import software.ulpgc.chess.userservice.infrastructure.adapters.persistence.SqliteUserStore;

import java.io.File;
import java.sql.SQLException;
import java.util.Map;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class Main {
    static void main() throws SQLException {
        UserStore store = new SqliteUserStore(new File("users.db"));
        Javalin.create(config -> init(config, store)).start(8082);
    }

    private static void init(JavalinConfig config, UserStore store) {
        config.routes.post("/users", new RegisterUserEndPoint(new RegisterUserUseCase(store)));
        config.routes.get("/users/{nickname}", new RetrieveUserEndPoint(new RetrieveUserUseCase(store)));
        config.routes.delete("/users/{nickname}", new DeleteUserEndPoint(new DeleteUserUseCase(store)));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> error(context, 400, exception.getMessage()));
        config.routes.exception(JsonParseException.class, (exception, context) -> error(context, 400, "Invalid JSON"));
        config.routes.exception(UserNotFoundException.class, (exception, context) -> error(context, 404, "User not found"));
        config.routes.exception(IllegalStateException.class, (exception, context) -> error(context, 409, exception.getMessage()));
    }

    private static void error(Context context, int status, String message) {
        context.status(status).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("error", message)));
    }
}
