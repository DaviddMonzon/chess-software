package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FivefoldRepetitionTest {
    private static final List<Move> KNIGHTS_OUT = List.of(Move.of("g1", "f3"), Move.of("g8", "f6"));
    private static final List<Move> KNIGHTS_BACK = List.of(Move.of("f3", "g1"), Move.of("f6", "g8"));

    @Test
    void positionRepeatedFiveTimesIsARepetition() {
        assertTrue(repetitionAfter(List.of(), cycles(4)));
    }

    @Test
    void positionRepeatedFourTimesIsNotARepetition() {
        assertFalse(repetitionAfter(List.of(), cycles(3)));
    }

    @Test
    void enPassantTargetThatCannotBeCapturedDoesNotChangeThePosition() {
        List<Move> blackKnightCycle = List.of(Move.of("b8", "c6"), Move.of("g1", "f3"), Move.of("c6", "b8"), Move.of("f3", "g1"));
        assertTrue(repetitionAfter(List.of(Move.of("e2", "e4")), Stream.generate(() -> blackKnightCycle).limit(4).flatMap(List::stream).toList()));
    }

    @Test
    void enPassantTargetThatCanBeCapturedChangesThePosition() {
        List<Move> opening = List.of(Move.of("e2", "e4"), Move.of("b8", "c6"), Move.of("e4", "e5"), Move.of("d7", "d5"));
        List<Move> cycle = List.of(Move.of("g1", "f3"), Move.of("c6", "b8"), Move.of("f3", "g1"), Move.of("b8", "c6"));
        assertFalse(repetitionAfter(opening, Stream.generate(() -> cycle).limit(4).flatMap(List::stream).toList()));
    }

    private static List<Move> cycles(int times) {
        return IntStream.range(0, times).boxed().flatMap(time -> Stream.concat(KNIGHTS_OUT.stream(), KNIGHTS_BACK.stream())).toList();
    }

    private static boolean repetitionAfter(List<Move> opening, List<Move> moves) {
        Game game = Stream.concat(opening.stream(), moves.stream()).reduce(Game.initial(), Game::with, (first, second) -> second);
        List<Position> positions = new GameReplay(game).positions().toList();
        return new FivefoldRepetition(positions).exists();
    }
}
