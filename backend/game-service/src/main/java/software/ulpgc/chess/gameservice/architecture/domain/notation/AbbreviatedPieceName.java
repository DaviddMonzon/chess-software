package software.ulpgc.chess.gameservice.architecture.domain.notation;

import software.ulpgc.chess.gameservice.architecture.model.Piece;

public class AbbreviatedPieceName {
    private final Piece piece;

    public AbbreviatedPieceName(Piece piece) {
        this.piece = piece;
    }

    public String text() {
        return switch (piece) {
            case WhitePawn, BlackPawn -> "";
            case WhiteKnight, BlackKnight -> "N";
            case WhiteBishop, BlackBishop -> "B";
            case WhiteRook, BlackRook -> "R";
            case WhiteQueen, BlackQueen -> "Q";
            case WhiteKing, BlackKing -> "K";
        };
    }
}
