package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toSet;

public class SeventyFiveMoveRule {
    private static final int MOVES_BY_EACH_PLAYER = 75;
    private final List<Position> positions;

    public SeventyFiveMoveRule(List<Position> positions) {
        this.positions = List.copyOf(positions);
    }

    public boolean applies() {
        return pliesWithoutCaptureOrPawnMove() >= 2 * MOVES_BY_EACH_PLAYER;
    }

    private long pliesWithoutCaptureOrPawnMove() {
        return IntStream.iterate(positions.size() - 1, index -> index > 0, index -> index - 1)
                .takeWhile(index -> isWithoutCaptureOrPawnMove(positions.get(index - 1), positions.get(index)))
                .count();
    }

    private static boolean isWithoutCaptureOrPawnMove(Position before, Position after) {
        return pieceCount(before) == pieceCount(after) && pawnSquares(before).equals(pawnSquares(after));
    }

    private static int pieceCount(Position position) {
        return position.board().pieces().size();
    }

    private static Set<Square> pawnSquares(Position position) {
        return position.board().pieces().entrySet().stream()
                .filter(entry -> entry.getValue().isPawn())
                .map(Map.Entry::getKey)
                .collect(toSet());
    }
}
