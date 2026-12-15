package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.playerservice.architecture.model.GameResult;

import java.util.Arrays;
import java.util.Optional;

public record ResultDto(String matchId, String white, String black, String result) {
    public String toMatchId() {
        return required(matchId, "matchId");
    }

    public String toWhite() {
        return required(white, "white");
    }

    public String toBlack() {
        return required(black, "black");
    }

    public GameResult toGameResult() {
        String value = required(result, "result");
        return Arrays.stream(GameResult.values())
                .filter(candidate -> candidate.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid result: " + result));
    }

    private static String required(String value, String field) {
        return Optional.ofNullable(value).orElseThrow(() -> new IllegalArgumentException("Missing " + field));
    }
}
