package software.ulpgc.chess.webapp.architecture.model;

public enum Outcome {
    Won, Lost, Drawn, Aborted, Ongoing, Waiting;

    public static Outcome of(Match match, String nickname) {
        if (match.isWaiting()) return Waiting;
        return match.result().map(result -> finished(result, match, nickname)).orElse(Ongoing);
    }

    private static Outcome finished(MatchResult result, Match match, String nickname) {
        if (result == MatchResult.Aborted) return Aborted;
        return result.winner().map(winner -> match.colorOf(nickname).filter(winner::equals).isPresent() ? Won : Lost).orElse(Drawn);
    }
}
