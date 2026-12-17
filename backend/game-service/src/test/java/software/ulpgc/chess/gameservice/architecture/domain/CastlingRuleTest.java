package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.CastlingRight;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.CastlingRight.*;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class CastlingRuleTest {
    private static final Map<Square, Piece> KINGS_AND_ROOKS = Map.of(
            Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("h1"), WhiteRook,
            Square.at("e8"), BlackKing, Square.at("a8"), BlackRook, Square.at("h8"), BlackRook);

    @Test
    void allowsBothWhiteCastlings() {
        assertTrue(rule(Map.of()).allows(Move.of("e1", "g1")));
        assertTrue(rule(Map.of()).allows(Move.of("e1", "c1")));
    }

    @Test
    void allowsBothBlackCastlings() {
        assertTrue(rule(Map.of()).allows(Move.of("e8", "g8")));
        assertTrue(rule(Map.of()).allows(Move.of("e8", "c8")));
    }

    @Test
    void rejectsCastlingWithoutTheCastlingRight() {
        Set<CastlingRight> rights = EnumSet.of(WhiteQueenside, BlackKingside, BlackQueenside);
        CastlingRule rule = new CastlingRule(new Position(new Board(KINGS_AND_ROOKS), new State(White, rights)));
        assertFalse(rule.allows(Move.of("e1", "g1")));
        assertTrue(rule.allows(Move.of("e1", "c1")));
    }

    @Test
    void rejectsCastlingWithAPieceBetweenKingAndRook() {
        assertFalse(rule(Map.of(Square.at("g1"), WhiteKnight)).allows(Move.of("e1", "g1")));
        assertFalse(rule(Map.of(Square.at("b1"), WhiteKnight)).allows(Move.of("e1", "c1")));
    }

    @Test
    void rejectsCastlingOutOfCheck() {
        assertFalse(rule(Map.of(Square.at("e4"), BlackQueen)).allows(Move.of("e1", "g1")));
    }

    @Test
    void rejectsCastlingThroughAnAttackedSquare() {
        CastlingRule rule = rule(Map.of(Square.at("f5"), BlackRook));
        assertFalse(rule.allows(Move.of("e1", "g1")));
        assertTrue(rule.allows(Move.of("e1", "c1")));
    }

    @Test
    void rejectsBlackCastlingThroughAnAttackedSquare() {
        CastlingRule rule = rule(Map.of(Square.at("d4"), WhiteRook));
        assertFalse(rule.allows(Move.of("e8", "c8")));
        assertTrue(rule.allows(Move.of("e8", "g8")));
    }

    @Test
    void rejectsCastlingWithoutTheRookOnItsSquare() {
        Map<Square, Piece> pieces = new HashMap<>(KINGS_AND_ROOKS);
        pieces.remove(Square.at("a1"));
        assertFalse(new CastlingRule(new Position(new Board(pieces), State.initial())).allows(Move.of("e1", "c1")));
    }

    @Test
    void rejectsCastlingWithAnOpponentRook() {
        Map<Square, Piece> pieces = new HashMap<>(KINGS_AND_ROOKS);
        pieces.put(Square.at("h1"), BlackRook);
        assertFalse(new CastlingRule(new Position(new Board(pieces), State.initial())).allows(Move.of("e1", "g1")));
    }

    @Test
    void rejectsAMoveThatIsNotACastling() {
        assertFalse(rule(Map.of()).allows(Move.of("e1", "f1")));
        assertFalse(rule(Map.of()).allows(Move.of("e1", "h1")));
    }

    @Test
    void rejectsCastlingWithAPieceThatIsNotTheKing() {
        CastlingRule rule = new CastlingRule(new Position(new Board(Map.of(Square.at("e1"), WhiteRook)), State.initial()));
        assertFalse(rule.allows(Move.of("e1", "g1")));
    }

    private static CastlingRule rule(Map<Square, Piece> extraPieces) {
        Map<Square, Piece> pieces = new HashMap<>(KINGS_AND_ROOKS);
        pieces.putAll(extraPieces);
        return new CastlingRule(new Position(new Board(pieces), State.initial()));
    }
}
