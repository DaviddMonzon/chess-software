package software.ulpgc.chess.gameservice.architecture.model;

public record Move(Square from, Square to) {
    public static Move of(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }

    public int fileOffset() {
        return to.file().ordinal() - from.file().ordinal();
    }

    public int rankOffset() {
        return to.rank().ordinal() - from.rank().ordinal();
    }
}
