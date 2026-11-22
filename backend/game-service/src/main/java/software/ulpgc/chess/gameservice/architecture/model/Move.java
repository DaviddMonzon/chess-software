package software.ulpgc.chess.gameservice.architecture.model;

import java.util.Optional;

public record Move(Square from, Square to, Optional<Piece> promotion) {
    public Move(Square from, Square to) {
        this(from, to, Optional.empty());
    }

    public static Move of(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }

    public static Move of(String from, String to, Piece promotion) {
        return new Move(Square.at(from), Square.at(to), Optional.of(promotion));
    }

    public int fileOffset() {
        return to.file().ordinal() - from.file().ordinal();
    }

    public int rankOffset() {
        return to.rank().ordinal() - from.rank().ordinal();
    }

    public boolean isStraight() {
        return (fileOffset() == 0) != (rankOffset() == 0);
    }

    public boolean isDiagonal() {
        return fileOffset() != 0 && Math.abs(fileOffset()) == Math.abs(rankOffset());
    }
}
