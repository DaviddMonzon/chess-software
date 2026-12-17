package software.ulpgc.chess.gameservice.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Position;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.BlackPawn;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhitePawn;

public class GameReplayTest {
    private final Game openGame = Game.initial().with(Move.of("e2", "e4")).with(Move.of("e7", "e5"));

    @Test
    void onlyPositionOfAGameWithoutMovesIsTheInitialOne() {
        assertEquals(List.of(Position.initial()), new GameReplay(Game.initial()).positions().toList());
    }

    @Test
    void lastPositionAppliesEveryMoveOfTheGame() {
        Position current = new GameReplay(openGame).positions().toList().getLast();
        assertEquals(Optional.of(WhitePawn), current.board().pieceAt(Square.at("e4")));
        assertEquals(Optional.of(BlackPawn), current.board().pieceAt(Square.at("e5")));
        assertEquals(Color.White, current.state().turn());
    }

    @Test
    void positionsStartWithTheInitialPosition() {
        assertEquals(Optional.of(Position.initial()), new GameReplay(openGame).positions().findFirst());
    }

    @Test
    void positionsHaveOneMorePositionThanMoves() {
        assertEquals(3, new GameReplay(openGame).positions().count());
    }

    @Test
    void gameCanBeWalkedThroughPositionByPosition() {
        List<Position> walked = new ArrayList<>();
        for (Position position : new GameReplay(openGame)) walked.add(position);
        assertEquals(new GameReplay(openGame).positions().toList(), walked);
    }
}
