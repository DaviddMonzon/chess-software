package software.ulpgc.chess.playerservice.architecture.usecases;

public class ResultAlreadyRecordedException extends RuntimeException {
    public ResultAlreadyRecordedException(String matchId) {
        super("Result already recorded for match: " + matchId);
    }
}
