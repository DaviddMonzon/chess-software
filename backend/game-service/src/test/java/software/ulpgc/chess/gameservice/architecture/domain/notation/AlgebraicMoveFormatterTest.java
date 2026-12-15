package software.ulpgc.chess.gameservice.architecture.domain.notation;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.domain.NextPosition;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;
import software.ulpgc.chess.gameservice.architecture.model.notation.AlgebraicMove;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class AlgebraicMoveFormatterTest {
    @Test
    void pawnAdvanceIsJustTheTargetSquare() {
        assertEquals(new AlgebraicMove("e4"), format(Position.initial(), "e2e4"));
    }

    @Test
    void pieceMoveStartsWithItsAbbreviation() {
        assertEquals(new AlgebraicMove("Nf3"), format(Position.initial(), "g1f3"));
    }

    @Test
    void pawnCaptureIncludesTheOriginFile() {
        assertEquals(new AlgebraicMove("exd5"), format(play("e2e4", "d7d5"), "e4d5"));
    }

    @Test
    void enPassantIsWrittenAsAnOrdinaryPawnCapture() {
        assertEquals(new AlgebraicMove("exd6"), format(play("e2e4", "a7a6", "e4e5", "d7d5"), "e5d6"));
    }

    @Test
    void castlingUsesItsOwnNotation() {
        assertEquals(new AlgebraicMove("O-O"), format(play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6"), "e1g1"));
    }

    @Test
    void checkmateEndsWithHash() {
        assertEquals(new AlgebraicMove("Qxf7#"), format(play("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6"), "h5f7"));
    }

    @Test
    void checkEndsWithPlus() {
        assertEquals(new AlgebraicMove("Qh5+"), format(play("e2e4", "f7f6"), "d1h5"));
    }

    @Test
    void promotionAddsThePieceAfterTheEqualsSign() {
        Position position = new Position(new Board(Map.of(
                Square.at("e7"), WhitePawn, Square.at("a1"), WhiteKing, Square.at("h7"), BlackKing)), new State(White, Set.of()));
        assertEquals(new AlgebraicMove("e8=Q"), new AlgebraicMoveFormatter(position, Move.of("e7", "e8", WhiteQueen)).format());
    }

    @Test
    void capturingPromotionThatGivesCheckCombinesEverySign() {
        Position position = new Position(new Board(Map.of(
                Square.at("e7"), WhitePawn, Square.at("d8"), BlackRook, Square.at("d6"), BlackKing, Square.at("a1"), WhiteKing)), new State(White, Set.of()));
        assertEquals(new AlgebraicMove("exd8=Q+"), new AlgebraicMoveFormatter(position, Move.of("e7", "d8", WhiteQueen)).format());
    }

    @Test
    void castlingThatGivesCheckEndsWithPlus() {
        Position position = new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("d8"), BlackKing)), new State(White, Set.of(CastlingRight.WhiteQueenside)));
        assertEquals(new AlgebraicMove("O-O-O+"), format(position, "e1c1"));
    }

    @Test
    void rivalKnightsAreDisambiguatedByFile() {
        assertEquals(new AlgebraicMove("Nbd2"), format(play("g1f3", "e7e5", "d2d3", "e5e4"), "b1d2"));
    }

    private static AlgebraicMove format(Position position, String move) {
        return new AlgebraicMoveFormatter(position, Move.of(move.substring(0, 2), move.substring(2))).format();
    }

    private static Position play(String... moves) {
        return Arrays.stream(moves)
                .map(move -> Move.of(move.substring(0, 2), move.substring(2)))
                .reduce(Position.initial(), (position, move) -> new NextPosition(position).after(move), (first, second) -> second);
    }
}
