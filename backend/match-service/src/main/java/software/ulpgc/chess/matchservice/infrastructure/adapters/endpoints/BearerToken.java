package software.ulpgc.chess.matchservice.infrastructure.adapters.endpoints;

import software.ulpgc.chess.matchservice.infrastructure.adapters.gateways.InvalidSessionException;

import java.util.Optional;

public class BearerToken {
    private static final String SCHEME = "Bearer ";

    public static String of(String authorization) {
        return Optional.ofNullable(authorization)
                .filter(header -> header.regionMatches(true, 0, SCHEME, 0, SCHEME.length()))
                .map(header -> header.substring(SCHEME.length()))
                .filter(token -> !token.isBlank())
                .orElseThrow(InvalidSessionException::new);
    }
}
