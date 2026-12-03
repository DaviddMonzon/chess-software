package software.ulpgc.chess.matchservice.architecture.model;

import java.util.Optional;

public record Move(String from, String to, Optional<String> promotion) {
}
