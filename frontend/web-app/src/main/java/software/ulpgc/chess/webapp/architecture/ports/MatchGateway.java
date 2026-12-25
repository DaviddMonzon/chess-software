package software.ulpgc.chess.webapp.architecture.ports;

import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Move;

import java.util.List;
import java.util.Optional;

public interface MatchGateway {
    String create(String token);

    List<Match> waiting();

    Optional<Match> byId(String id);

    void join(String token, String id);

    void move(String token, String id, Move move);

    void resign(String token, String id);

    List<Match> historyOf(String nickname);

    String scoresheetOf(String id);
}
