package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class PgnMovetextSection {
    private final Scoresheet scoresheet;

    public PgnMovetextSection(Scoresheet scoresheet) {
        this.scoresheet = scoresheet;
    }

    public String text() {
        return Stream.concat(moveTokens(), Stream.of(new PgnGameTerminationMarker(scoresheet).text()))
                .collect(Collectors.joining(" "))
                .replaceAll("(.{1,79})(?: |$)", "$1\n")
                .strip();
    }

    private Stream<String> moveTokens() {
        return IntStream.range(0, scoresheet.moves().size()).boxed().flatMap(this::tokensOf);
    }

    private Stream<String> tokensOf(int index) {
        String move = scoresheet.moves().get(index).value();
        return index % 2 == 0 ? Stream.of((index / 2 + 1) + ".", move) : Stream.of(move);
    }
}
