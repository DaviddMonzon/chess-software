package software.ulpgc.chess.gameservice.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Square;

import java.util.Arrays;
import java.util.Optional;

public class JsonGameSerializer {
    private final Gson gson = new Gson();

    public String serialize(Game game) {
        return gson.toJson(game.moves().stream().map(StoredMove::of).toList());
    }

    public Game deserialize(String json) {
        return new Game(Arrays.stream(gson.fromJson(json, StoredMove[].class)).map(StoredMove::toMove).toList());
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
