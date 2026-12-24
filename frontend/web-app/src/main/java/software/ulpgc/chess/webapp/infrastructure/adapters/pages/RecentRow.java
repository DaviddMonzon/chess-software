package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Outcome;

public record RecentRow(String rival, OutcomeText outcome) {
    public static RecentRow of(Match match, String nickname) {
        return new RecentRow(match.rivalOf(nickname).orElse("—"), new OutcomeText(Outcome.of(match, nickname)));
    }
}
