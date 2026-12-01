package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Game;
import software.ulpgc.chess.gameservice.architecture.model.Position;

import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class GameReplay {
    private final Game game;

    public GameReplay(Game game) {
        this.game = game;
    }

    public Stream<Position> positions() {
        return Stream.concat(Stream.of(Position.initial()), positionsAfterEachMove());
    }

    public Position current() {
        return positions().reduce((previous, next) -> next).orElseThrow();
    }

    private Stream<Position> positionsAfterEachMove() {
        return game.moves().stream()
                .gather(Gatherers.scan(Position::initial, (position, move) -> new NextPosition(position).after(move)));
    }
}
