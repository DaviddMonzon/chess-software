package software.ulpgc.chess.gameservice.infrastructure.adapters.pgn;

import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;

import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PgnTagPairSection {
    private final Scoresheet scoresheet;

    public PgnTagPairSection(Scoresheet scoresheet) {
        this.scoresheet = scoresheet;
    }

    public String text() {
        return Stream.of(
                tagPair("Event", "?"),
                tagPair("Site", "?"),
                tagPair("Date", date()),
                tagPair("Round", "-"),
                tagPair("White", scoresheet.white().orElse("?")),
                tagPair("Black", scoresheet.black().orElse("?")),
                tagPair("Result", new PgnGameTerminationMarker(scoresheet).text())
        ).collect(Collectors.joining("\n"));
    }

    private String date() {
        return scoresheet.date().map(DateTimeFormatter.ofPattern("yyyy.MM.dd")::format).orElse("????.??.??");
    }

    private static String tagPair(String name, String value) {
        return "[" + name + " \"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"]";
    }
}
