package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Ranking;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RankingPage;

public class RankingEndPoint implements SignedInHandler {
    private final PlayerGateway players;
    private final Site site;

    public RankingEndPoint(PlayerGateway players, Site site) {
        this.players = players;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        PlayerPanel me = players.byNickname(session.nickname()).map(PlayerPanel::of).orElse(PlayerPanel.unknown(session.nickname()));
        site.show(context, "ranking", "Ranking", "ranking", RankingPage.of(new Ranking(players.ranking()), me));
    }
}
