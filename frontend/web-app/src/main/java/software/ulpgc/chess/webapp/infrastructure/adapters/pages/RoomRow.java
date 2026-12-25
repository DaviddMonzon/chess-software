package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Room;

import java.time.Instant;

public record RoomRow(String id, String room, String creator, int rating, String waiting, boolean mine) {
    public static RoomRow of(Room room, String nickname, Instant now) {
        return new RoomRow(room.match().id(), room.match().room(), room.match().white(), room.rating(),
                SpanishText.ago(room.match().createdAt(), now), room.match().white().equalsIgnoreCase(nickname));
    }
}
