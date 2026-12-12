package software.ulpgc.chess.playerservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.playerservice.architecture.domain.RatedGame;

public record RatedGameDto(PlayerDto white, PlayerDto black) {
    public static RatedGameDto of(RatedGame game) {
        return new RatedGameDto(PlayerDto.of(game.updatedWhite()), PlayerDto.of(game.updatedBlack()));
    }
}
