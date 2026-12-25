package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

public record PlayerCard(String nickname, String initial, String photoUrl, int rating, String color) {
    public static PlayerCard waiting(String color) {
        return new PlayerCard("", "?", "", 0, color);
    }

    public boolean isWaiting() {
        return nickname.isEmpty();
    }
}
