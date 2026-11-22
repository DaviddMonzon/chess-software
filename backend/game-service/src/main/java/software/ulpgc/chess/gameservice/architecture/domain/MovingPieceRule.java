package software.ulpgc.chess.gameservice.architecture.domain;

import software.ulpgc.chess.gameservice.architecture.model.Move;
import software.ulpgc.chess.gameservice.architecture.model.Piece;
import software.ulpgc.chess.gameservice.architecture.model.Position;

public record MovingPieceRule(Position position) implements Rule {
    @Override
    public boolean allows(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> ruleFor(piece).allows(move))
                .orElse(false);
    }

    private Rule ruleFor(Piece piece) {
        return switch (piece) {
            case WhitePawn, BlackPawn -> new PawnRule(position, piece.color());
            case WhiteKnight, BlackKnight -> new KnightRule();
            case WhiteBishop, BlackBishop -> new BishopRule(position);
            case WhiteRook, BlackRook -> new RookRule(position);
            case WhiteQueen, BlackQueen -> new QueenRule(position);
            case WhiteKing, BlackKing -> new KingRule();
        };
    }
}
