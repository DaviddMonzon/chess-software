package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRoomsUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RecentRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RoomRow;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RoomsPage;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public class RoomsEndPoint implements SignedInHandler {
    private static final int RECENT = 5;
    private final RetrieveRoomsUseCase rooms;
    private final MatchGateway matches;
    private final PlayerGateway players;
    private final Site site;

    public RoomsEndPoint(RetrieveRoomsUseCase rooms, MatchGateway matches, PlayerGateway players, Site site) {
        this.rooms = rooms;
        this.matches = matches;
        this.players = players;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        Instant now = Instant.now(site.clock());
        List<RoomRow> rows = rooms.execute().stream().map(room -> RoomRow.of(room, session.nickname(), now)).sorted(Comparator.comparing(row -> !row.mine())).toList();
        PlayerPanel me = players.byNickname(session.nickname()).map(PlayerPanel::of).orElse(PlayerPanel.unknown(session.nickname()));
        site.show(context, "rooms", "Salas", "rooms", new RoomsPage(rows, me, recentOf(session.nickname())));
    }

    private List<RecentRow> recentOf(String nickname) {
        return matches.historyOf(nickname).stream().filter(Match::isFinished).limit(RECENT).map(match -> RecentRow.of(match, nickname)).toList();
    }
}
