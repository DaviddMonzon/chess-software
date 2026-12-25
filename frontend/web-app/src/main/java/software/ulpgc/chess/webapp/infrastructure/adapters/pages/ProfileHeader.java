package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.util.List;

public record ProfileHeader(String nickname, String name, String photoUrl, PlayerPanel stats, List<HistoryRow> history) {
    public String initial() {
        return SpanishText.initialOf(name.isBlank() ? nickname : name);
    }
}
