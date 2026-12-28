package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRecentMatchesUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRoomsUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RecentRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RoomRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RoomsPage;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public class RoomsEndPoint implements SignedInHandler {
    private final RetrieveRoomsUseCase rooms;
    private final RetrieveRecentMatchesUseCase retrieveRecentMatches;
    private final RetrievePlayerUseCase retrievePlayer;
    private final Site site;

    public RoomsEndPoint(RetrieveRoomsUseCase rooms, RetrieveRecentMatchesUseCase retrieveRecentMatches, RetrievePlayerUseCase retrievePlayer, Site site) {
        this.rooms = rooms;
        this.retrieveRecentMatches = retrieveRecentMatches;
        this.retrievePlayer = retrievePlayer;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        Instant now = Instant.now(site.clock());
        List<RoomRow> rows = rooms.execute().stream().map(room -> RoomRow.of(room, session.nickname(), now)).sorted(Comparator.comparing(row -> !row.mine())).toList();
        PlayerPanel me = retrievePlayer.execute(session.nickname()).map(PlayerPanel::of).orElse(PlayerPanel.unknown(session.nickname()));
        site.show(context, "rooms", "Salas", "rooms", new RoomsPage(rows, me, recentOf(session.nickname())));
    }

    private List<RecentRow> recentOf(String nickname) {
        return retrieveRecentMatches.execute(nickname).stream().map(match -> RecentRow.of(match, nickname)).toList();
    }
}
