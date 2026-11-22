package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class AttackDetectorTest {
    private final Position position = new Position(new Board(Map.of(
            Square.at("a1"), WhiteRook, Square.at("a3"), WhitePawn, Square.at("e4"), WhitePawn,
            Square.at("g1"), WhiteKnight, Square.at("h8"), BlackRook, Square.at("f3"), BlackKnight, Square.at("c6"), BlackPawn)), State.initial());
    private final AttackDetector white = new AttackDetector(position, White);
    private final AttackDetector black = new AttackDetector(position, Black);

    @Test
    void detectsARookAttack() {
        assertTrue(white.isAttacked(Square.at("a2")));
        assertTrue(black.isAttacked(Square.at("h1")));
    }

    @Test
    void ignoresAnAttackBlockedByAPiece() {
        assertFalse(white.isAttacked(Square.at("a5")));
    }

    @Test
    void detectsAKnightAttack() {
        assertTrue(white.isAttacked(Square.at("h3")));
    }

    @Test
    void detectsAPawnAttackOnAnEmptyDiagonalSquare() {
        assertTrue(white.isAttacked(Square.at("d5")));
        assertTrue(white.isAttacked(Square.at("f5")));
    }

    @Test
    void detectsABlackPawnAttackDownwards() {
        assertTrue(black.isAttacked(Square.at("b5")));
        assertTrue(black.isAttacked(Square.at("d5")));
        assertFalse(black.isAttacked(Square.at("c5")));
        assertFalse(black.isAttacked(Square.at("b7")));
    }

    @Test
    void ignoresTheSquareInFrontOfAPawn() {
        assertFalse(white.isAttacked(Square.at("e5")));
    }

    @Test
    void detectsAnAttackOnASquareOccupiedByAnOpponentPiece() {
        assertTrue(white.isAttacked(Square.at("f3")));
    }

    @Test
    void onlyCountsPiecesOfTheAttackerColor() {
        assertFalse(black.isAttacked(Square.at("a2")));
        assertFalse(white.isAttacked(Square.at("h4")));
    }

    @Test
    void givesCheckWhenTheOpponentKingIsAttacked() {
        assertTrue(new AttackDetector(new Position(new Board(Map.of(Square.at("e1"), WhiteRook, Square.at("e8"), BlackKing)), State.initial()), White).givesCheck());
    }

    @Test
    void doesNotGiveCheckWhenTheOpponentKingIsSafe() {
        assertFalse(new AttackDetector(new Position(new Board(Map.of(Square.at("a1"), WhiteRook, Square.at("e8"), BlackKing)), State.initial()), White).givesCheck());
    }

    @Test
    void doesNotGiveCheckWhenThereIsNoOpponentKing() {
        assertFalse(white.givesCheck());
    }
}
