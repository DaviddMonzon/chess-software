package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;

import java.time.Instant;
import java.util.Optional;

public record MatchJson(String id, String gameId, String white, String black, String createdAt, String result) {
    public Match toMatch() {
        return new Match(id, gameId, white, Optional.ofNullable(black), Instant.parse(createdAt), Optional.ofNullable(result).map(MatchResult::valueOf));
    }
}
