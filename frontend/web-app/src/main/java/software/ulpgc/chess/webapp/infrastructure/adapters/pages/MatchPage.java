package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

public record MatchPage(String id, String room, String you, PlayerCard top, PlayerCard bottom, String date, boolean finished, String sure, String backLink) {
    public boolean flipped() {
        return you.equals("Black");
    }

    public boolean plays() {
        return !you.isEmpty();
    }

    public String yourColor() {
        return flipped() ? "negras" : "blancas";
    }
}
