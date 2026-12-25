package software.ulpgc.chess.webapp.architecture.ports;

import software.ulpgc.chess.webapp.architecture.model.Game;

import java.util.List;
import java.util.Map;

public interface GameGateway {
    Game byId(String id);

    List<Map<String, String>> positionsOf(String id);
}
