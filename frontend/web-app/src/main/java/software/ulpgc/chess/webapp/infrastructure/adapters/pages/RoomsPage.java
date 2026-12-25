package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.util.List;

public record RoomsPage(List<RoomRow> rooms, PlayerPanel me, List<RecentRow> recent) {
    public int count() {
        return rooms.size();
    }
}
