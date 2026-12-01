package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.toSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class LegalMovesTest {
    private final List<Move> initialMoves = new LegalMoves(Position.initial()).all();

    @Test
    void initialPositionHasTwentyLegalMoves() {
        assertEquals(20, initialMoves.size());
    }

    @Test
    void includesPawnAndKnightMoves() {
        assertTrue(initialMoves.contains(Move.of("e2", "e4")));
        assertTrue(initialMoves.contains(Move.of("g1", "f3")));
    }

    @Test
    void excludesIllegalMoves() {
        assertFalse(initialMoves.contains(Move.of("e2", "e5")));
        assertFalse(initialMoves.contains(Move.of("e7", "e5")));
    }

    @Test
    void onlyIncludesMovesOfTheSideToMove() {
        assertTrue(initialMoves.stream().allMatch(move -> Position.initial().board().pieceAt(move.from()).orElseThrow().color() == Color.White));
    }

    @Test
    void onlyIncludesMovesThatGetOutOfCheck() {
        Position inCheck = new Position(new Board(Map.of(
                Square.at("e1"), WhiteKing, Square.at("a2"), WhiteRook, Square.at("e8"), BlackRook)), new State(Color.White, Set.of()));
        assertEquals(Set.of(Move.of("e1", "d1"), Move.of("e1", "d2"), Move.of("e1", "f1"), Move.of("e1", "f2"), Move.of("a2", "e2")),
                Set.copyOf(new LegalMoves(inCheck).all()));
    }

    @Test
    void isNotEmptyWhenThereAreLegalMoves() {
        assertFalse(new LegalMoves(Position.initial()).isEmpty());
    }

    @Test
    void isEmptyWhenThereAreNoLegalMoves() {
        Position stalemate = new Position(new Board(Map.of(
                Square.at("a8"), BlackKing, Square.at("b6"), WhiteQueen, Square.at("e1"), WhiteKing)), new State(Color.Black, Set.of()));
        assertTrue(new LegalMoves(stalemate).isEmpty());
    }

    @Test
    void aPawnReachingTheLastRankGivesFourPromotions() {
        Position promotion = new Position(new Board(Map.of(
                Square.at("a1"), WhiteKing, Square.at("e7"), WhitePawn, Square.at("a8"), BlackKing)), new State(Color.White, Set.of()));
        assertEquals(Set.of(Move.of("e7", "e8", WhiteQueen), Move.of("e7", "e8", WhiteRook),
                        Move.of("e7", "e8", WhiteBishop), Move.of("e7", "e8", WhiteKnight)),
                new LegalMoves(promotion).all().stream().filter(move -> move.from().equals(Square.at("e7"))).collect(toSet()));
    }
}
