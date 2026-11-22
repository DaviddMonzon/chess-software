package software.ulpgc.chess.gameservice.architecture.model;

public enum Color {
    White, Black;

    public Color opposite() {
        return this == White ? Black : White;
    }
}
