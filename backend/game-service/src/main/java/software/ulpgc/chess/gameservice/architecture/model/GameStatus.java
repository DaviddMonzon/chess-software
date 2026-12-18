package software.ulpgc.chess.gameservice.architecture.model;

public enum GameStatus {
    Ongoing, Check, Checkmate, Stalemate, InsufficientMaterial, FivefoldRepetition, SeventyFiveMoveRule, WhiteResigned, BlackResigned;

    public static GameStatus resignationOf(Color color) {
        return color == Color.White ? WhiteResigned : BlackResigned;
    }

    public boolean isOver() {
        return this != Ongoing && this != Check;
    }
}
