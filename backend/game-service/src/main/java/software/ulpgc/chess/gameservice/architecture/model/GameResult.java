package software.ulpgc.chess.gameservice.architecture.model;

public enum GameResult {
    WhiteWins, BlackWins, Draw, Unfinished;

    public static GameResult of(GameStatus status, Color turn) {
        return switch (status) {
            case Checkmate -> turn == Color.White ? BlackWins : WhiteWins;
            case WhiteResigned -> BlackWins;
            case BlackResigned -> WhiteWins;
            case Stalemate, InsufficientMaterial, FivefoldRepetition, SeventyFiveMoveRule -> Draw;
            case Ongoing, Check -> Unfinished;
        };
    }
}
