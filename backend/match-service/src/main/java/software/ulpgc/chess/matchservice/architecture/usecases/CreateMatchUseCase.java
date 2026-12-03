package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;
import software.ulpgc.chess.matchservice.architecture.ports.MatchStore;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class CreateMatchUseCase {
    private final MatchStore store;
    private final GameGateway gateway;

    public CreateMatchUseCase(MatchStore store, GameGateway gateway) {
        this.store = store;
        this.gateway = gateway;
    }

    public String execute(String white) {
        Match match = new Match(UUID.randomUUID().toString(), gateway.create(), white, Optional.empty(), LocalDate.now());
        store.save(match);
        return match.id();
    }
}
