package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Outcome;

public record HistoryRow(String id, String date, String rival, boolean white, OutcomeText outcome) {
    public static HistoryRow of(Match match, String nickname, SpanishText text) {
        return new HistoryRow(match.id(), text.date(match.createdAt()), match.rivalOf(nickname).orElse("—"),
                match.colorOf(nickname).filter(Color.White::equals).isPresent(), new OutcomeText(Outcome.of(match, nickname)));
    }

    public String color() {
        return white ? "Blancas" : "Negras";
    }

    public boolean hasRival() {
        return !rival.equals("—");
    }
}
