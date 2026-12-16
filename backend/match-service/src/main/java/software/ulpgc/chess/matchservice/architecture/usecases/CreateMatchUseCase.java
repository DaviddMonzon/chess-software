package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;
import software.ulpgc.chess.matchservice.architecture.ports.PlayerGateway;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class CreateMatchUseCase {
    private final MatchStore store;
    private final GameGateway games;
    private final PlayerGateway players;

    public CreateMatchUseCase(MatchStore store, GameGateway games, PlayerGateway players) {
        this.store = store;
        this.games = games;
        this.players = players;
    }

    public String execute(String white) {
        if (!players.exists(white)) throw new PlayerNotFoundException(white);
        Match match = Match.of(UUID.randomUUID().toString(), games.create(), white, Instant.now().truncatedTo(ChronoUnit.MILLIS));
        store.save(match);
        return match.id();
    }
}
