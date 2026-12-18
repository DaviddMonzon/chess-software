package software.ulpgc.chess.matchservice.architecture.usecases;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.GameResult;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;
import software.ulpgc.chess.matchservice.architecture.ports.GameGateway;

import java.util.Optional;

public class FakeGameGateway implements GameGateway {
    private final String moveStatus;
    private Color turn;
    private String status = "Ongoing";
    private int moveCount;
    private String movedGameId;
    private Move movedMove;
    private Color resignedColor;

    public FakeGameGateway(Color turn) {
        this(turn, "Ongoing");
    }

    public FakeGameGateway(Color turn, String moveStatus) {
        this(turn, moveStatus, 1);
    }

    public FakeGameGateway(Color turn, String moveStatus, int moveCount) {
        this.turn = turn;
        this.moveStatus = moveStatus;
        this.moveCount = moveCount;
    }

    @Override
    public String create() {
        return "g1";
    }

    @Override
    public GameOverview overview(String gameId) {
        return new GameOverview(turn, moveCount, resultOf(status));
    }

    private Optional<GameResult> resultOf(String status) {
        return switch (status) {
            case "Checkmate" -> Optional.of(turn == Color.White ? GameResult.BlackWins : GameResult.WhiteWins);
            case "Stalemate", "InsufficientMaterial", "FivefoldRepetition", "SeventyFiveMoveRule" -> Optional.of(GameResult.Draw);
            case "WhiteResigned" -> Optional.of(GameResult.BlackWins);
            case "BlackResigned" -> Optional.of(GameResult.WhiteWins);
            default -> Optional.empty();
        };
    }

    @Override
    public String move(String gameId, Move move) {
        this.movedGameId = gameId;
        this.movedMove = move;
        this.turn = turn == Color.White ? Color.Black : Color.White;
        this.status = moveStatus;
        this.moveCount++;
        return moveStatus;
    }

    @Override
    public void resign(String gameId, Color color) {
        this.resignedColor = color;
        this.status = color + "Resigned";
    }

    @Override
    public String scoresheet(Match match) {
        return match.white() + " " + match.black().orElse("?") + " " + match.createdAt();
    }

    public String movedGameId() {
        return movedGameId;
    }

    public Move movedMove() {
        return movedMove;
    }

    public Color resignedColor() {
        return resignedColor;
    }
}
