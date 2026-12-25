package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record Form(Map<String, List<String>> values) {
    public String get(String name) {
        return Optional.ofNullable(values.get(name)).flatMap(list -> list.stream().findFirst()).map(String::strip).orElse("");
    }

    public String secret(String name) {
        return Optional.ofNullable(values.get(name)).flatMap(list -> list.stream().findFirst()).orElse("");
    }
}
