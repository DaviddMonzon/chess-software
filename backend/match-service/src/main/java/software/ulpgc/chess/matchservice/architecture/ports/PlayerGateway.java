package software.ulpgc.chess.matchservice.architecture.ports;

import software.ulpgc.chess.matchservice.architecture.model.GameResult;

public interface PlayerGateway {
    boolean exists(String nickname);

    void record(String matchId, String white, String black, GameResult result);
}
