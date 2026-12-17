package software.ulpgc.chess.matchservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;

public record MatchDto(String id, String gameId, String white, String black, String createdAt, String result) {
    public static MatchDto of(Match match) {
        return new MatchDto(match.id(), match.gameId(), match.white(), match.black().orElse(null), match.createdAt().toString(), match.result().map(GameResult::name).orElse(null));
    }
}
