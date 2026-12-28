package software.ulpgc.chess.userservice.architecture.ports;

public interface AuthenticationGateway {
    String nicknameOf(String token);
}
