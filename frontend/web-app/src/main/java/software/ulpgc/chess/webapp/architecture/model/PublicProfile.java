package software.ulpgc.chess.webapp.architecture.model;

import java.util.Optional;

public record PublicProfile(String nickname, String name, Optional<String> photoUrl) {
}
