package software.ulpgc.chess.webapp.architecture.model;

import java.util.Arrays;
import java.util.List;

public record Scoresheet(String pgn) {
    private static final String MOVE_NUMBER = "\\d+\\.+";
    private static final List<String> TERMINATION_MARKERS = List.of("1-0", "0-1", "1/2-1/2", "*");

    public List<String> sanMoves() {
        return Arrays.stream(movetext().split("\\s+")).filter(token -> !token.isBlank()).filter(token -> !token.matches(MOVE_NUMBER)).filter(token -> !TERMINATION_MARKERS.contains(token)).toList();
    }

    private String movetext() {
        return pgn.lines().filter(line -> !line.startsWith("[")).reduce("", (text, line) -> text + " " + line);
    }
}
