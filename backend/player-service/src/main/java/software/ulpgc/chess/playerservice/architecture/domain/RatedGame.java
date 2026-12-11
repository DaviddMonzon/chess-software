package software.ulpgc.chess.playerservice.architecture.domain;

import software.ulpgc.chess.playerservice.architecture.model.GameResult;
import software.ulpgc.chess.playerservice.architecture.model.Player;

public class RatedGame {
    private final Player white;
    private final Player black;
    private final GameResult result;

    public RatedGame(Player white, Player black, GameResult result) {
        this.white = white;
        this.black = black;
        this.result = result;
    }

    public Player updatedWhite() {
        return white.after(result.whiteScore(), new RatingChange(white, black, result.whiteScore()).value());
    }

    public Player updatedBlack() {
        return black.after(result.blackScore(), new RatingChange(black, white, result.blackScore()).value());
    }
}
