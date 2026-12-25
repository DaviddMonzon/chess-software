package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Outcome;

import java.util.Map;

public record OutcomeText(Outcome outcome) {
    private static final Map<Outcome, String> LABELS = Map.of(Outcome.Won, "Ganada", Outcome.Lost, "Perdida", Outcome.Drawn, "Tablas",
            Outcome.Aborted, "Abortada", Outcome.Ongoing, "En curso", Outcome.Waiting, "Esperando rival");
    private static final Map<Outcome, String> TONES = Map.of(Outcome.Won, "won", Outcome.Lost, "lost", Outcome.Drawn, "muted",
            Outcome.Aborted, "muted", Outcome.Ongoing, "live", Outcome.Waiting, "live");

    public String label() {
        return LABELS.get(outcome);
    }

    public String tone() {
        return TONES.get(outcome);
    }

    public boolean isLive() {
        return outcome == Outcome.Ongoing || outcome == Outcome.Waiting;
    }
}
