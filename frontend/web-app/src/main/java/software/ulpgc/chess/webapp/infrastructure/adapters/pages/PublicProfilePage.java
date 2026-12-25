package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

public record PublicProfilePage(ProfileHeader header) {
    public boolean own() {
        return false;
    }
}
