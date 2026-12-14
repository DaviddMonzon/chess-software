package software.ulpgc.chess.playerservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

public class InternalEndPoint implements Handler {
    public static final String HEADER = "Service-Key";
    private final String key;
    private final Handler endPoint;

    public InternalEndPoint(String key, Handler endPoint) {
        this.key = key;
        this.endPoint = endPoint;
    }

    @Override
    public void handle(Context context) throws Exception {
        if (!isValid(context.header(HEADER))) throw new InvalidServiceKeyException();
        endPoint.handle(context);
    }

    private boolean isValid(String received) {
        return Optional.ofNullable(received)
                .map(value -> MessageDigest.isEqual(value.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8)))
                .orElse(false);
    }
}
