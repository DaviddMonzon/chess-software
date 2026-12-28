package software.ulpgc.chess.matchservice.architecture.ports;

public interface AuthenticationGateway {
    String nicknameOf(String token);
}
