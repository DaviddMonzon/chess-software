package software.ulpgc.chess.webapp.architecture.model;

public enum GameStatus {
    Ongoing, Check, Checkmate, Stalemate, InsufficientMaterial, FivefoldRepetition, SeventyFiveMoveRule, WhiteResigned, BlackResigned;

    public boolean isOver() {
        return this != Ongoing && this != Check;
    }
}
