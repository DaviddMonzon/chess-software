package software.ulpgc.chess.gameservice.architecture.model;

public record Square(File file, Rank rank) {
    public static Square at(String square) {
        if (!square.matches("[a-h][1-8]")) throw new IllegalArgumentException("Invalid square: " + square);
        return new Square(File.of(square.charAt(0)), Rank.of(square.charAt(1) - '0'));
    }
}
