package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.LichessGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;

public class ExportToLichessUseCase {
    private final MatchGateway matches;
    private final LichessGateway lichess;

    public ExportToLichessUseCase(MatchGateway matches, LichessGateway lichess) {
        this.matches = matches;
        this.lichess = lichess;
    }

    public String execute(String id) {
        return lichess.importedUrlOf(matches.scoresheetOf(id));
    }
}
