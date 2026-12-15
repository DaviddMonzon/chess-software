package software.ulpgc.chess.matchservice.architecture.ports;

import software.ulpgc.chess.matchservice.architecture.model.Color;
import software.ulpgc.chess.matchservice.architecture.model.GameOverview;
import software.ulpgc.chess.matchservice.architecture.model.Match;
import software.ulpgc.chess.matchservice.architecture.model.Move;

public interface GameGateway {
    String create();

    GameOverview overview(String gameId);

    String move(String gameId, Move move);

    String resign(String gameId, Color color);

    String scoresheet(Match match);
}
