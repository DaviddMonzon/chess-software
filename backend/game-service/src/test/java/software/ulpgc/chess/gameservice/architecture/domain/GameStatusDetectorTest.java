package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.*;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class GameStatusDetectorTest {
    @Test
    void initialPositionIsOngoing() {
        assertEquals(Ongoing, new GameStatusDetector(Position.initial()).status());
    }

    @Test
    void detectsACheck() {
        assertEquals(Check, new GameStatusDetector(play("e2e4", "f7f6", "d1h5")).status());
    }

    @Test
    void detectsACheckmate() {
        assertEquals(Checkmate, new GameStatusDetector(play("f2f3", "e7e5", "g2g4", "d8h4")).status());
    }

    @Test
    void detectsAStalemate() {
        Position stalemate = new Position(new Board(Map.of(
                Square.at("a8"), BlackKing, Square.at("b6"), WhiteQueen, Square.at("e1"), WhiteKing)), new State(Black, Set.of()));
        assertEquals(Stalemate, new GameStatusDetector(stalemate).status());
    }

    @Test
    void detectsInsufficientMaterial() {
        Position kingAgainstKing = new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("e8"), BlackKing)), new State(Black, Set.of()));
        assertEquals(InsufficientMaterial, new GameStatusDetector(kingAgainstKing).status());
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
