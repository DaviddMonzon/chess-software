package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;

import java.util.Map;
import java.util.Optional;

import static java.util.Map.entry;

public record EndingText(MatchResult result, GameStatus status, Optional<Color> viewer) {
    private static final Map<GameStatus, String> REASONS = Map.ofEntries(entry(GameStatus.Checkmate, "jaque mate"),
            entry(GameStatus.WhiteResigned, "rendición"), entry(GameStatus.BlackResigned, "rendición"), entry(GameStatus.Stalemate, "ahogado"),
            entry(GameStatus.FivefoldRepetition, "repetición"), entry(GameStatus.InsufficientMaterial, "material insuficiente"),
            entry(GameStatus.SeventyFiveMoveRule, "la regla de las 75 jugadas"));

    public String reason() {
        if (result == MatchResult.Aborted) return "Sin jugadas";
        String reason = REASONS.getOrDefault(status, "");
        return reason.substring(0, 1).toUpperCase() + reason.substring(1);
    }

    public String title() {
        if (result == MatchResult.Aborted) return "Partida abortada";
        return result.winner().map(this::winnerTitle).orElse("Tablas");
    }

    public String summary() {
        if (result == MatchResult.Aborted) return "Abortada";
        return result.winner().map(this::winnerSummary).orElse("Tablas") + " por " + REASONS.getOrDefault(status, "acuerdo");
    }

    private String winnerTitle(Color winner) {
        return viewer.map(color -> color == winner ? "Has ganado" : "Has perdido").orElse(winner == Color.White ? "Ganan blancas" : "Ganan negras");
    }

    private String winnerSummary(Color winner) {
        return viewer.map(color -> color == winner ? "Victoria" : "Derrota").orElse(winner == Color.White ? "Victoria de blancas" : "Victoria de negras");
    }
}
