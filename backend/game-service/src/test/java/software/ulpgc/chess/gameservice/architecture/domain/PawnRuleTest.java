package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class PawnRuleTest {
    private final Position initial = Position.initial();
    private final Position blocked = new Position(new Board(Map.of(
            Square.at("e2"), WhitePawn, Square.at("e3"), BlackKnight,
            Square.at("d2"), WhitePawn, Square.at("d4"), BlackKnight,
            Square.at("e7"), BlackPawn, Square.at("e6"), WhiteKnight)), State.initial());
    private final Position midgame = new Position(new Board(Map.of(
            Square.at("e4"), WhitePawn, Square.at("d5"), BlackPawn,
            Square.at("f5"), BlackKnight, Square.at("d3"), BlackKnight, Square.at("c6"), WhiteKnight, Square.at("h6"), BlackPawn)), State.initial());

    @Test
    void allowsAdvancingOneSquare() {
        assertTrue(new PawnRule(initial, White).allows(Move.of("e2", "e3")));
        assertTrue(new PawnRule(initial, Black).allows(Move.of("e7", "e6")));
    }

    @Test
    void allowsAdvancingTwoSquaresFromTheStartingRank() {
        assertTrue(new PawnRule(initial, White).allows(Move.of("e2", "e4")));
        assertTrue(new PawnRule(initial, Black).allows(Move.of("e7", "e5")));
    }

    @Test
    void rejectsAdvancingTwoSquaresAwayFromTheStartingRank() {
        assertFalse(new PawnRule(midgame, White).allows(Move.of("e4", "e6")));
        assertFalse(new PawnRule(midgame, Black).allows(Move.of("h6", "h4")));
    }

    @Test
    void rejectsAdvancingThreeSquares() {
        assertFalse(new PawnRule(initial, White).allows(Move.of("e2", "e5")));
    }

    @Test
    void rejectsMovingBackwards() {
        assertFalse(new PawnRule(midgame, White).allows(Move.of("e4", "e3")));
        assertFalse(new PawnRule(midgame, Black).allows(Move.of("d5", "d6")));
    }

    @Test
    void rejectsMovingSideways() {
        assertFalse(new PawnRule(midgame, White).allows(Move.of("e4", "d4")));
    }

    @Test
    void rejectsAdvancingOntoAnOccupiedSquare() {
        assertFalse(new PawnRule(blocked, White).allows(Move.of("e2", "e3")));
        assertFalse(new PawnRule(blocked, Black).allows(Move.of("e7", "e6")));
    }

    @Test
    void rejectsAdvancingTwoSquaresOverAPiece() {
        assertFalse(new PawnRule(blocked, White).allows(Move.of("e2", "e4")));
    }

    @Test
    void rejectsAdvancingTwoSquaresOntoAPiece() {
        assertFalse(new PawnRule(blocked, White).allows(Move.of("d2", "d4")));
    }

    @Test
    void allowsAWhitePawnToCaptureDiagonallyUpwards() {
        assertTrue(new PawnRule(midgame, White).allows(Move.of("e4", "d5")));
        assertTrue(new PawnRule(midgame, White).allows(Move.of("e4", "f5")));
    }

    @Test
    void allowsABlackPawnToCaptureDiagonallyDownwards() {
        assertTrue(new PawnRule(midgame, Black).allows(Move.of("d5", "e4")));
    }

    @Test
    void rejectsMovingDiagonallyWithoutCapturing() {
        assertFalse(new PawnRule(initial, White).allows(Move.of("e2", "d3")));
    }

    @Test
    void rejectsCapturingBackwards() {
        assertFalse(new PawnRule(midgame, White).allows(Move.of("e4", "d3")));
        assertFalse(new PawnRule(midgame, Black).allows(Move.of("d5", "c6")));
    }

    @Test
    void allowsCapturingEnPassantOnTheTargetSquare() {
        assertTrue(new PawnRule(enPassant(Square.at("d6")), White).allows(Move.of("e5", "d6")));
    }

    @Test
    void rejectsMovingDiagonallyToAnEmptySquareThatIsNotTheTarget() {
        assertFalse(new PawnRule(enPassant(Square.at("d6")), White).allows(Move.of("e5", "f6")));
    }

    @Test
    void allowsABlackPawnToCaptureEnPassant() {
        Position position = new Position(new Board(Map.of(Square.at("d4"), BlackPawn, Square.at("e4"), WhitePawn)),
                new State(Black, Set.of(), Optional.of(Square.at("e3"))));
        assertTrue(new PawnRule(position, Black).allows(Move.of("d4", "e3")));
    }

    private static Position enPassant(Square target) {
        return new Position(new Board(Map.of(Square.at("e5"), WhitePawn, Square.at("d5"), BlackPawn)),
                new State(White, Set.of(), Optional.of(target)));
    }
}
