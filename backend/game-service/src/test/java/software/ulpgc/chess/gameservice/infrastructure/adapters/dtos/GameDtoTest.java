package software.ulpgc.chess.gameservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.gameservice.architecture.model.Board;
import software.ulpgc.chess.gameservice.architecture.model.GameOverview;
import software.ulpgc.chess.gameservice.architecture.model.Move;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.gameservice.architecture.model.Color.Black;
import static software.ulpgc.chess.gameservice.architecture.model.Color.White;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.Unfinished;
import static software.ulpgc.chess.gameservice.architecture.model.GameResult.WhiteWins;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.BlackResigned;
import static software.ulpgc.chess.gameservice.architecture.model.GameStatus.Ongoing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteKing;
import static software.ulpgc.chess.gameservice.architecture.model.Piece.WhiteQueen;

public class GameDtoTest {
    private final GameOverview overview = new GameOverview(List.of(Move.of("e2", "e4")), Board.initial(), Black, Ongoing, List.of(Move.of("e7", "e5")));

    @Test
    void movesAreConverted() {
        assertEquals(List.of(new MoveDto("e2", "e4", null)), GameDto.of(overview).moves());
    }

    @Test
    void boardIsKeyedBySquareName() {
        assertEquals(WhiteKing, GameDto.of(overview).board().get("e1"));
    }

    @Test
    void turnStatusAndUnfinishedResultAreKept() {
        GameDto dto = GameDto.of(overview);
        assertEquals(List.of(Black, Ongoing, Unfinished), List.of(dto.turn(), dto.status(), dto.result()));
    }

    @Test
    void legalMovesAreConverted() {
        assertEquals(List.of(new MoveDto("e7", "e5", null)), GameDto.of(overview).legalMoves());
    }

    @Test
    void promotionsInLegalMovesKeepThePiece() {
        GameOverview promotion = new GameOverview(List.of(), Board.initial(), White, Ongoing, List.of(Move.of("a7", "a8", WhiteQueen)));
        assertEquals(List.of(new MoveDto("a7", "a8", "WhiteQueen")), GameDto.of(promotion).legalMoves());
    }

    @Test
    void resignationGivesTheResult() {
        GameOverview resigned = new GameOverview(List.of(), Board.initial(), White, BlackResigned, List.of());
        assertEquals(WhiteWins, GameDto.of(resigned).result());
    }
}
