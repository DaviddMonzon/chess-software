package software.ulpgc.chess.authenticationservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.authenticationservice.architecture.usecases.InvalidSessionException;

import java.util.Optional;

public class BearerToken {
    private static final String PREFIX = "Bearer ";

    public static String of(Context context) {
        return Optional.ofNullable(context.header("Authorization"))
                .filter(header -> header.startsWith(PREFIX))
                .map(header -> header.substring(PREFIX.length()))
                .orElseThrow(InvalidSessionException::new);
    }
}
