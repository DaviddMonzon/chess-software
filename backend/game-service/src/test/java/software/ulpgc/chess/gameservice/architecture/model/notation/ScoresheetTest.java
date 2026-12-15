package software.ulpgc.chess.gameservice.architecture.model.notation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;

public class ScoresheetTest {
    private final Scoresheet scoresheet = Scoresheet.of(List.of(new AlgebraicMove("e4")), Black, Ongoing);

    @Test
    void newScoresheetHasNoPlayersNorDate() {
        assertEquals(Optional.empty(), scoresheet.white());
        assertEquals(Optional.empty(), scoresheet.black());
        assertEquals(Optional.empty(), scoresheet.date());
    }

    @Test
    void playersAndDateAreAddedFluently() {
        Scoresheet filled = scoresheet.withWhite("magnus").withBlack("hikaru").withDate(LocalDate.of(2026, 12, 15));
        assertEquals(Optional.of("magnus"), filled.white());
        assertEquals(Optional.of("hikaru"), filled.black());
        assertEquals(Optional.of(LocalDate.of(2026, 12, 15)), filled.date());
    }

    @Test
    void addingPlayersKeepsTheMovesTurnAndStatus() {
        Scoresheet filled = scoresheet.withWhite("magnus");
        assertEquals(List.of(new AlgebraicMove("e4")), filled.moves());
        assertEquals(Black, filled.turn());
        assertEquals(Ongoing, filled.status());
    }

    @Test
    void movesCannotBeChangedFromOutside() {
        List<AlgebraicMove> moves = new ArrayList<>(List.of(new AlgebraicMove("e4")));
        Scoresheet copy = Scoresheet.of(moves, White, Ongoing);
        moves.add(new AlgebraicMove("e5"));
        assertEquals(1, copy.moves().size());
    }
}
