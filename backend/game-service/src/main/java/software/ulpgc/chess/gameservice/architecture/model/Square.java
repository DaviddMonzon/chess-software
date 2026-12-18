package software.ulpgc.chess.gameservice.architecture.model;

import java.util.Arrays;
import java.util.stream.Stream;

public record Square(File file, Rank rank) {
    public static Square at(String square) {
        if (!square.matches("[a-h][1-8]")) throw new IllegalArgumentException("Invalid square: " + square);
        return new Square(File.of(square.charAt(0)), Rank.of(square.charAt(1) - '0'));
    }

    public String name() {
        return String.valueOf(file.symbol()) + rank.value();
    }

    public boolean isLight() {
        return (file.ordinal() + rank.ordinal()) % 2 == 1;
    }

    public Square towards(Square target) {
        return new Square(File.values()[file.ordinal() + Integer.signum(target.file.ordinal() - file.ordinal())],
                Rank.values()[rank.ordinal() + Integer.signum(target.rank.ordinal() - rank.ordinal())]);
    }

    public static Stream<Square> all() {
        return Arrays.stream(File.values()).flatMap(file -> Arrays.stream(Rank.values()).map(rank -> new Square(file, rank)));
    }
}
