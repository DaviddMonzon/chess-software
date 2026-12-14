package software.ulpgc.chess.userservice.architecture.ports;

public interface PlayerGateway {
    void create(String nickname, String skillLevel);
}
