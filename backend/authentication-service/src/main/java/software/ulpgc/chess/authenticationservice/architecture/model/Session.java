package software.ulpgc.chess.authenticationservice.architecture.model;

import java.time.Instant;

public record Session(String token, String nickname, Instant expiresAt) {
    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }

    @Override
    public String toString() {
        return "Session[token=****, nickname=" + nickname + ", expiresAt=" + expiresAt + "]";
    }
}
