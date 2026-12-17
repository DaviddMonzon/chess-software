package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import software.ulpgc.chess.matchservice.architecture.model.Match;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ScoresheetTags {
    private final Match match;

    public ScoresheetTags(Match match) {
        this.match = match;
    }

    public String query() {
        return Stream.of(Optional.of("white=" + encoded(match.white())), match.black().map(black -> "black=" + encoded(black)), Optional.of("date=" + date()))
                .flatMap(Optional::stream)
                .collect(Collectors.joining("&"));
    }

    private LocalDate date() {
        return LocalDate.ofInstant(match.createdAt(), ZoneOffset.UTC);
    }

    private static String encoded(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
