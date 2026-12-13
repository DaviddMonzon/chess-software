package software.ulpgc.chess.gameservice.architecture.usecases;

public class IllegalMoveException extends RuntimeException {
    public IllegalMoveException() {
        super("Illegal move");
    }
}
