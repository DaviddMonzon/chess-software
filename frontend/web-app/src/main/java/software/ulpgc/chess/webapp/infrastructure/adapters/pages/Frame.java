package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

public record Frame(String title, String nickname, String tab) {
    public boolean rooms() {
        return tab.equals("rooms");
    }

    public boolean ranking() {
        return tab.equals("ranking");
    }

    public boolean profile() {
        return tab.equals("profile");
    }
}
