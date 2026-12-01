package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class PromotionRuleTest {
    private final PromotionRule rule = new PromotionRule(new Position(new Board(Map.of(
            Square.at("e7"), WhitePawn, Square.at("d2"), BlackPawn, Square.at("e2"), WhitePawn, Square.at("g1"), WhiteKnight)),
            State.initial()));

    @Test
    void allowsPromotingToQueenRookBishopOrKnight() {
        assertTrue(rule.allows(Move.of("e7", "e8", WhiteQueen)));
        assertTrue(rule.allows(Move.of("e7", "e8", WhiteRook)));
        assertTrue(rule.allows(Move.of("e7", "e8", WhiteBishop)));
        assertTrue(rule.allows(Move.of("e7", "e8", WhiteKnight)));
    }

    @Test
    void allowsABlackPawnToPromoteOnTheFirstRank() {
        assertTrue(rule.allows(Move.of("d2", "d1", BlackQueen)));
    }

    @Test
    void rejectsReachingTheLastRankWithoutPromoting() {
        assertFalse(rule.allows(Move.of("e7", "e8")));
    }

    @Test
    void rejectsPromotingToAKingOrAPawn() {
        assertFalse(rule.allows(Move.of("e7", "e8", WhiteKing)));
        assertFalse(rule.allows(Move.of("e7", "e8", WhitePawn)));
    }

    @Test
    void rejectsPromotingToAPieceOfTheOpponentColor() {
        assertFalse(rule.allows(Move.of("e7", "e8", BlackQueen)));
    }

    @Test
    void rejectsPromotingBeforeTheLastRank() {
        assertFalse(rule.allows(Move.of("e2", "e3", WhiteQueen)));
    }

    @Test
    void rejectsPromotingAPieceThatIsNotAPawn() {
        assertFalse(rule.allows(Move.of("g1", "f3", WhiteQueen)));
    }

    @Test
    void allowsAnOrdinaryMoveWithoutPromotion() {
        assertTrue(rule.allows(Move.of("e2", "e4")));
    }
}
