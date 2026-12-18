package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;
import software.ulpgc.chess.gameservice.architecture.model.State;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.CastlingRight.BlackKingside;
import static software.ulpgc.chess.gameservice.architecture.model.CastlingRight.WhiteQueenside;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackKing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhitePawn;

public class FenPositionTest {
    @Test
    void initialPositionIsRead() {
        assertEquals(Position.initial(), new FenPosition("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1").position());
    }

    @Test
    void piecesAreReadOnTheirSquares() {
        Position position = new FenPosition("4k3/8/8/8/4P3/8/8/8 b - e3 0 1").position();
        assertEquals(Optional.of(BlackKing), position.board().pieceAt(Square.at("e8")));
        assertEquals(Optional.of(WhitePawn), position.board().pieceAt(Square.at("e4")));
        assertEquals(2, position.board().pieces().size());
    }

    @Test
    void turnCastlingRightsAndEnPassantTargetAreRead() {
        State state = new FenPosition("r3k2r/8/8/8/3pP3/8/8/R3K2R b Qk e3 0 1").position().state();
        assertEquals(new State(Black, Set.of(WhiteQueenside, BlackKingside), Optional.of(Square.at("e3"))), state);
    }
}
