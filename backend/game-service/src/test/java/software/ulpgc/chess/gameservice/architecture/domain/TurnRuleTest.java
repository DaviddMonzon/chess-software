package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;

public class TurnRuleTest {
    private final TurnRule whiteToMove = new TurnRule(Position.initial());
    private final TurnRule blackToMove = new TurnRule(new Position(Board.initial(), new State(Black, Set.of())));

    @Test
    void allowsWhiteToMoveAWhitePieceOnWhitesTurn() {
        assertTrue(whiteToMove.allows(Move.of("e2", "e4")));
    }

    @Test
    void rejectsWhiteMovingABlackPieceOnWhitesTurn() {
        assertFalse(whiteToMove.allows(Move.of("e7", "e5")));
    }

    @Test
    void allowsBlackToMoveABlackPieceOnBlacksTurn() {
        assertTrue(blackToMove.allows(Move.of("e7", "e5")));
    }

    @Test
    void rejectsMovingAWhitePieceOnBlacksTurn() {
        assertFalse(blackToMove.allows(Move.of("e2", "e4")));
    }

    @Test
    void rejectsMovingFromAnEmptySquare() {
        assertFalse(whiteToMove.allows(Move.of("e3", "e4")));
    }
}
