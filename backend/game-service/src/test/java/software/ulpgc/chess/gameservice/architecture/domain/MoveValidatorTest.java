package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator(Position.initial());

    @Test
    void acceptsAMoveThatEveryRuleAllows() {
        assertTrue(validator.isLegal(Move.of("e2", "e4")));
    }

    @Test
    void rejectsAMoveThatBreaksTheTurnRule() {
        assertFalse(validator.isLegal(Move.of("e7", "e5")));
    }

    @Test
    void rejectsAMoveThatBreaksTheCaptureRule() {
        assertFalse(validator.isLegal(Move.of("d1", "d2")));
    }

    @Test
    void rejectsAMoveThatBreaksTheMovingPieceRule() {
        assertFalse(validator.isLegal(Move.of("g1", "g3")));
    }

    @Test
    void allowsAKnightToJumpOverPieces() {
        assertTrue(validator.isLegal(Move.of("g1", "f3")));
    }

    @Test
    void rejectsAMoveThatBreaksTheKingSafetyRule() {
        MoveValidator inCheck = new MoveValidator(play("e2e4", "f7f6", "d1h5"));
        assertFalse(inCheck.isLegal(Move.of("a7", "a6")));
        assertTrue(inCheck.isLegal(Move.of("g7", "g6")));
    }

    @Test
    void allowsCastlingInARealGame() {
        assertTrue(new MoveValidator(play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6")).isLegal(Move.of("e1", "g1")));
    }

    @Test
    void rejectsCastlingOntoAnAttackedSquare() {
        Position position = new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("h1"), WhiteRook, Square.at("g8"), BlackRook, Square.at("a8"), BlackKing)), State.initial());
        assertFalse(new MoveValidator(position).isLegal(Move.of("e1", "g1")));
    }

    @Test
    void allowsCapturingEnPassantRightAfterTheDoubleAdvance() {
        assertTrue(new MoveValidator(play("e2e4", "a7a6", "e4e5", "d7d5")).isLegal(Move.of("e5", "d6")));
    }

    @Test
    void rejectsCapturingEnPassantOneMoveTooLate() {
        assertFalse(new MoveValidator(play("e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "h7h6")).isLegal(Move.of("e5", "d6")));
    }

    @Test
    void rejectsCapturingEnPassantWhenItExposesTheKingAlongTheRank() {
        Position position = new Position(new Board(Map.of(
                Square.at("a5"), WhiteKing, Square.at("b5"), WhitePawn, Square.at("c5"), BlackPawn,
                Square.at("h5"), BlackRook, Square.at("h8"), BlackKing)),
                new State(White, Set.of(), Optional.of(Square.at("c6"))));
        assertFalse(new MoveValidator(position).isLegal(Move.of("b5", "c6")));
    }

    @Test
    void requiresAPromotionPieceWhenAPawnReachesTheLastRank() {
        MoveValidator validator = new MoveValidator(new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("a7"), WhitePawn, Square.at("h8"), BlackKing)), State.initial()));
        assertTrue(validator.isLegal(Move.of("a7", "a8", WhiteQueen)));
        assertFalse(validator.isLegal(Move.of("a7", "a8")));
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
