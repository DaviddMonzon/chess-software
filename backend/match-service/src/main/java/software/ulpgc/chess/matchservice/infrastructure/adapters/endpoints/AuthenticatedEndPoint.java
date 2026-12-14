package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.HttpAuthenticationGateway;

public class AuthenticatedEndPoint implements Handler {
    private static final String NICKNAME = "nickname";
    private final HttpAuthenticationGateway authentication;
    private final Handler endPoint;

    public AuthenticatedEndPoint(HttpAuthenticationGateway authentication, Handler endPoint) {
        this.authentication = authentication;
        this.endPoint = endPoint;
    }

    public static String nicknameOf(Context context) {
        return context.attribute(NICKNAME);
    }

    @Override
    public void handle(Context context) throws Exception {
        context.attribute(NICKNAME, authentication.nicknameOf(BearerToken.of(context.header("Authorization"))));
        endPoint.handle(context);
    }
}
