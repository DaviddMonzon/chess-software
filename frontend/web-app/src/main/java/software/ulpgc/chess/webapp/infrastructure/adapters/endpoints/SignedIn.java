package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public record SignedIn(AuthenticationGateway authentication) {
    public SignedInEndPoint with(SignedInHandler handler) {
        return new SignedInEndPoint(authentication, handler);
    }
}
