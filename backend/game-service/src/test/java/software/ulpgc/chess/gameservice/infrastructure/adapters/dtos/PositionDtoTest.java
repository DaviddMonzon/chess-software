package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackQueen;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhitePawn;

public class PositionDtoTest {
    private final PositionDto initial = PositionDto.of(Position.initial());

    @Test
    void boardIsKeyedBySquareName() {
        assertEquals(WhitePawn, initial.board().get("e2"));
        assertEquals(BlackQueen, initial.board().get("d8"));
    }

    @Test
    void boardHasOnlyTheOccupiedSquares() {
        assertEquals(32, initial.board().size());
    }

    @Test
    void turnIsKept() {
        assertEquals(White, initial.turn());
    }
}
