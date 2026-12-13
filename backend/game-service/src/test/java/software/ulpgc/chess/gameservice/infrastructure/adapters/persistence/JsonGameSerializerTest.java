package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

public class JsonGameSerializerTest {
    private final JsonGameSerializer serializer = new JsonGameSerializer();

    @Test
    void initialGameHasAnEmptyListOfMoves() {
        assertEquals("{\"moves\":[]}", serializer.serialize(Game.initial()));
    }

    @Test
    void moveIsWrittenWithItsSquares() {
        assertEquals("{\"moves\":[{\"from\":\"e2\",\"to\":\"e4\"}]}", serializer.serialize(Game.initial().with(Move.of("e2", "e4"))));
    }

    @Test
    void resignationIsWrittenWithItsColor() {
        assertEquals("{\"moves\":[],\"resignedBy\":\"Black\"}", serializer.serialize(Game.initial().resign(Black)));
    }

    @Test
    void gameIsReadBackWithItsMoves() {
        Game game = Game.initial().with(Move.of("e2", "e4")).with(Move.of("a7", "a8", WhiteQueen));
        assertEquals(game, serializer.deserialize(serializer.serialize(game)));
    }

    @Test
    void resignedGameIsReadBackWithItsResignation() {
        Game game = Game.initial().with(Move.of("e2", "e4")).resign(Black);
        assertEquals(game, serializer.deserialize(serializer.serialize(game)));
    }
}
