package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.gameservice.architecture.model.Color;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.GameResult;
import software.ulpgc.chess.gameservice.architecture.model.GameStatus;
import software.ulpgc.chess.gameservice.architecture.model.Piece;

import java.util.List;
import java.util.Map;

public record GameDto(List<MoveDto> moves, Map<String, Piece> board, Color turn, GameStatus status, GameResult result, List<MoveDto> legalMoves) {
    public static GameDto of(GameOverview overview) {
        return new GameDto(movesOf(overview), PositionDto.boardOf(overview.board()), overview.turn(), overview.status(), GameResult.of(overview.status(), overview.turn()), legalMovesOf(overview));
    }

    private static List<MoveDto> movesOf(GameOverview overview) {
        return overview.moves().stream().map(MoveDto::of).toList();
    }

    private static List<MoveDto> legalMovesOf(GameOverview overview) {
        return overview.legalMoves().stream().map(MoveDto::of).toList();
    }
}
