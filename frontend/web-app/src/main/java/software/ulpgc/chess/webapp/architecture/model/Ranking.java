package software.ulpgc.chess.webapp.architecture.model;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public record Ranking(List<Player> players) {
    public OptionalInt positionOf(String nickname) {
        return IntStream.range(0, players.size()).filter(index -> players.get(index).nickname().equalsIgnoreCase(nickname)).map(index -> index + 1).findFirst();
    }
}
