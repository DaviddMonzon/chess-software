package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveProfileUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.MatchPage;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PlayerCard;

import java.util.Optional;

public class MatchEndPoint implements SignedInHandler {
    private final RetrieveMatchUseCase retrieveMatch;
    private final RetrieveProfileUseCase retrieveProfile;
    private final PlayerCards cards;
    private final Site site;

    public MatchEndPoint(RetrieveMatchUseCase retrieveMatch, RetrieveProfileUseCase retrieveProfile, PlayerCards cards, Site site) {
        this.retrieveMatch = retrieveMatch;
        this.retrieveProfile = retrieveProfile;
        this.cards = cards;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        Match match = retrieveMatch.execute(context.pathParam("id")).orElseThrow(NotFoundResponse::new);
        Optional<Color> you = match.colorOf(session.nickname());
        Color bottom = you.orElse(Color.White);
        site.show(context, "match", "Sala " + match.room(), "", new MatchPage(match.id(), match.room(), you.map(Color::name).orElse(""),
                cardOf(match, bottom == Color.White ? Color.Black : Color.White), cardOf(match, bottom), site.text().date(match.createdAt()),
                match.isFinished(), sureOf(session), "/players/" + session.nickname()));
    }

    private PlayerCard cardOf(Match match, Color color) {
        return match.playerOf(color).map(nickname -> cards.of(nickname, color)).orElse(PlayerCard.waiting(color.name()));
    }

    private String sureOf(Session session) {
        return retrieveProfile.execute(session.token()).gender() == Gender.Female ? "segura" : "seguro";
    }
}
