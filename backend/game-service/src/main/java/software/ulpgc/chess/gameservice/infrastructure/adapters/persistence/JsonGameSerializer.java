package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.List;
import java.util.Optional;

public class JsonGameSerializer {
    private final Gson gson = new Gson();

    public String serialize(Game game) {
        return gson.toJson(StoredGame.of(game));
    }

    public Game deserialize(String json) {
        return gson.fromJson(json, StoredGame.class).toGame();
    }

    private record StoredGame(List<StoredMove> moves, String resignedBy) {
        static StoredGame of(Game game) {
            return new StoredGame(game.moves().stream().map(StoredMove::of).toList(), game.resignedBy().map(Color::name).orElse(null));
        }

        Game toGame() {
            return new Game(moves.stream().map(StoredMove::toMove).toList(), Optional.ofNullable(resignedBy).map(Color::valueOf));
        }
    }

    private record StoredMove(String from, String to, String promotion) {
        static StoredMove of(Move move) {
            return new StoredMove(move.from().name(), move.to().name(), move.promotion().map(Piece::name).orElse(null));
        }

        Move toMove() {
            return new Move(Square.at(from), Square.at(to), Optional.ofNullable(promotion).map(Piece::valueOf));
        }
    }
}
