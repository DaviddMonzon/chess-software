package software.ulpgc.chess.authenticationservice.architecture.ports;

import java.util.Optional;

public interface UserGateway {
    Optional<String> registeredNickname(String nickname);
}
