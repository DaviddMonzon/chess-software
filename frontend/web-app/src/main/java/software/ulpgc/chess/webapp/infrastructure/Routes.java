package software.ulpgc.chess.webapp.infrastructure;

import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.webapp.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchStateUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRoomsUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ChangeEmailEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ChangePasswordEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.CloseAccountEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.CreateRoomEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.JoinMatchEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.LichessEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.LogInEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.LogOutEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.MatchEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.MatchStateEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.MoveEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.PlayerCards;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.PlayerEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.PositionsEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ProfileEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ProfileHeaders;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ProfileView;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.RankingEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ResignEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.RoomsEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.ScoresheetEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.SignUpEndPoint;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.SignedIn;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.Site;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.UpdateProfileEndPoint;

public class Routes {
    public static void registerIn(JavalinConfig config, Gateways gateways, Site site) {
        LogInEndPoint logIn = new LogInEndPoint(gateways.authentication(), site);
        SignUpEndPoint signUp = new SignUpEndPoint(new CreateAccountUseCase(gateways.authentication(), gateways.users()), site);
        config.routes.get("/", context -> context.redirect("/rooms"));
        config.routes.get("/login", logIn);
        config.routes.post("/login", logIn::logIn);
        config.routes.get("/signup", signUp);
        config.routes.post("/signup", signUp::signUp);
        registerGameIn(config, gateways, site);
        registerProfileIn(config, gateways, site);
    }

    private static void registerGameIn(JavalinConfig config, Gateways gateways, Site site) {
        SignedIn signedIn = new SignedIn(gateways.authentication());
        config.routes.post("/logout", signedIn.with(new LogOutEndPoint(gateways.authentication())));
        config.routes.get("/rooms", signedIn.with(new RoomsEndPoint(new RetrieveRoomsUseCase(gateways.matches(), gateways.players()), gateways.matches(), gateways.players(), site)));
        config.routes.post("/rooms", signedIn.with(new CreateRoomEndPoint(gateways.matches())));
        config.routes.get("/matches/{id}", signedIn.with(new MatchEndPoint(gateways.matches(), gateways.users(), new PlayerCards(gateways.users(), gateways.players()), site)));
        config.routes.get("/matches/{id}/state", signedIn.with(new MatchStateEndPoint(new RetrieveMatchStateUseCase(gateways.matches(), gateways.games()), gateways.players())));
        config.routes.get("/matches/{id}/positions", signedIn.with(new PositionsEndPoint(gateways.matches(), gateways.games())));
        config.routes.get("/matches/{id}/scoresheet", signedIn.with(new ScoresheetEndPoint(gateways.matches())));
        config.routes.post("/matches/{id}/lichess", signedIn.with(new LichessEndPoint(gateways.matches(), gateways.lichess())));
        config.routes.post("/matches/{id}/join", signedIn.with(new JoinMatchEndPoint(gateways.matches())));
        config.routes.post("/matches/{id}/moves", signedIn.with(new MoveEndPoint(gateways.matches())));
        config.routes.post("/matches/{id}/resignation", signedIn.with(new ResignEndPoint(gateways.matches())));
        config.routes.get("/ranking", signedIn.with(new RankingEndPoint(gateways.players(), site)));
    }

    private static void registerProfileIn(JavalinConfig config, Gateways gateways, Site site) {
        SignedIn signedIn = new SignedIn(gateways.authentication());
        ProfileHeaders headers = new ProfileHeaders(gateways.users(), gateways.players(), gateways.matches(), site);
        ProfileView view = new ProfileView(gateways.users(), headers, site);
        ProfileEndPoint profile = new ProfileEndPoint(view);
        config.routes.get("/players/{nickname}", signedIn.with(new PlayerEndPoint(headers, site)));
        config.routes.get("/profile", signedIn.with(profile));
        config.routes.get("/profile/{panel}", signedIn.with(profile::panel));
        config.routes.post("/profile/edit", signedIn.with(new UpdateProfileEndPoint(gateways.users(), view)));
        config.routes.post("/profile/email", signedIn.with(new ChangeEmailEndPoint(gateways.authentication(), view)));
        config.routes.post("/profile/password", signedIn.with(new ChangePasswordEndPoint(gateways.authentication(), view)));
        config.routes.post("/profile/closure", signedIn.with(new CloseAccountEndPoint(new CloseAccountUseCase(gateways.authentication(), gateways.users()), view)));
    }
}
