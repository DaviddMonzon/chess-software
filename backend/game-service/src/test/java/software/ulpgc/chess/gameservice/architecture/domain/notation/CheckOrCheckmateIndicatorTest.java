package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackKing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteKing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteKnight;

public class CheckOrCheckmateIndicatorTest {
    @Test
    void noCheckHasNoIndicator() {
        assertEquals("", new CheckOrCheckmateIndicator(play("e2e4")).text());
    }

    @Test
    void checkIsMarkedWithPlus() {
        assertEquals("+", new CheckOrCheckmateIndicator(play("e2e4", "f7f6", "d1h5")).text());
    }

    @Test
    void checkmateIsMarkedWithHash() {
        assertEquals("#", new CheckOrCheckmateIndicator(play("f2f3", "e7e5", "g2g4", "d8h4")).text());
    }

    @Test
    void checkThatLeavesInsufficientMaterialIsStillMarkedWithPlus() {
        Board board = new Board(Map.of(Square.at("a1"), WhiteKing, Square.at("f7"), WhiteKnight, Square.at("h8"), BlackKing));
        assertEquals("+", new CheckOrCheckmateIndicator(new Position(board, new State(Color.Black, Set.of()))).text());
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
