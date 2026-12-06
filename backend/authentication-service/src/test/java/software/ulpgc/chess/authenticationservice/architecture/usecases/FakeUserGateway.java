package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.ports.UserGateway;

import java.util.Optional;
import java.util.stream.Stream;

public class FakeUserGateway implements UserGateway {
    private final String[] registeredNicknames;

    public FakeUserGateway(String... registeredNicknames) {
        this.registeredNicknames = registeredNicknames;
    }

    @Override
    public Optional<String> registeredNickname(String nickname) {
        return Stream.of(registeredNicknames).filter(registered -> registered.equalsIgnoreCase(nickname)).findFirst();
    }
}
