package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRankingUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerPanel;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RankingPage;

public class RankingEndPoint implements SignedInHandler {
    private final RetrieveRankingUseCase retrieveRanking;
    private final RetrievePlayerUseCase retrievePlayer;
    private final Site site;

    public RankingEndPoint(RetrieveRankingUseCase retrieveRanking, RetrievePlayerUseCase retrievePlayer, Site site) {
        this.retrieveRanking = retrieveRanking;
        this.retrievePlayer = retrievePlayer;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        PlayerPanel me = retrievePlayer.execute(session.nickname()).map(PlayerPanel::of).orElse(PlayerPanel.unknown(session.nickname()));
        site.show(context, "ranking", "Ranking", "ranking", RankingPage.of(retrieveRanking.execute(), me));
    }
}
