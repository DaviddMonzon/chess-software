package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.*;

public class SeventyFiveMoveRuleTest {
    private static final Position RooksOnBoard = positionWith(Map.of(Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("e8"), BlackKing, Square.at("h8"), BlackRook));
    private static final Position RookCaptured = positionWith(Map.of(Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook, Square.at("e8"), BlackKing));
    private static final Position PawnOnSecondRank = positionWith(Map.of(Square.at("e1"), WhiteKing, Square.at("a2"), WhitePawn, Square.at("e8"), BlackKing));
    private static final Position PawnOnThirdRank = positionWith(Map.of(Square.at("e1"), WhiteKing, Square.at("a3"), WhitePawn, Square.at("e8"), BlackKing));

    @Test
    void seventyFiveMovesByEachPlayerWithoutCaptureOrPawnMoveApply() {
        assertTrue(new SeventyFiveMoveRule(Collections.nCopies(151, RooksOnBoard)).applies());
    }

    @Test
    void oneMoveLessDoesNotApply() {
        assertFalse(new SeventyFiveMoveRule(Collections.nCopies(150, RooksOnBoard)).applies());
    }

    @Test
    void captureRestartsTheCount() {
        List<Position> positions = Stream.concat(Stream.of(RooksOnBoard), Collections.nCopies(150, RookCaptured).stream()).toList();
        assertFalse(new SeventyFiveMoveRule(positions).applies());
    }

    @Test
    void pawnMoveRestartsTheCount() {
        List<Position> positions = Stream.concat(Stream.of(PawnOnSecondRank), Collections.nCopies(150, PawnOnThirdRank).stream()).toList();
        assertFalse(new SeventyFiveMoveRule(positions).applies());
    }

    @Test
    void newGameDoesNotApply() {
        assertFalse(new SeventyFiveMoveRule(List.of(Position.initial())).applies());
    }

    private static Position positionWith(Map<Square, Piece> pieces) {
        return new Position(new Board(pieces), new State(White, Set.of()));
    }
}
