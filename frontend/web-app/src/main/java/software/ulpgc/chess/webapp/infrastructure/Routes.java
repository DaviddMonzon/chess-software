package software.ulpgc.chess.webapp.infrastructure;

import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.webapp.architecture.usecases.ChangeEmailUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.ChangePasswordUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.CreateRoomUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.ExportToLichessUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.JoinMatchUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.LogInUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.LogOutUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchStateUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerProfileUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePlayerUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePositionsUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveProfileUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrievePublicProfileUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRankingUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRecentMatchesUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveRoomsUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveScoresheetUseCase;
import software.ulpgc.chess.webapp.architecture.usecases.UpdateProfileUseCase;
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
        LogInEndPoint logIn = new LogInEndPoint(new LogInUseCase(gateways.authentication()), site);
        SignUpEndPoint signUp = new SignUpEndPoint(new CreateAccountUseCase(gateways.authentication(), gateways.users()), site);
        config.routes.get("/", context -> context.redirect("/rooms"));
        config.routes.get("/login", logIn);
        config.routes.post("/login", logIn::logIn);
        config.routes.get("/signup", signUp);
        config.routes.post("/signup", signUp::signUp);
        registerRoomsIn(config, gateways, site);
        registerMatchIn(config, gateways, site);
        registerProfileIn(config, gateways, site);
    }

    private static void registerRoomsIn(JavalinConfig config, Gateways gateways, Site site) {
        SignedIn signedIn = new SignedIn(gateways.authentication());
        RetrievePlayerUseCase retrievePlayer = new RetrievePlayerUseCase(gateways.players());
        config.routes.post("/logout", signedIn.with(new LogOutEndPoint(new LogOutUseCase(gateways.authentication()))));
        config.routes.get("/rooms", signedIn.with(new RoomsEndPoint(new RetrieveRoomsUseCase(gateways.matches(), gateways.players()), new RetrieveRecentMatchesUseCase(gateways.matches()), retrievePlayer, site)));
        config.routes.post("/rooms", signedIn.with(new CreateRoomEndPoint(new CreateRoomUseCase(gateways.matches()))));
        config.routes.get("/ranking", signedIn.with(new RankingEndPoint(new RetrieveRankingUseCase(gateways.players()), retrievePlayer, site)));
    }

    private static void registerMatchIn(JavalinConfig config, Gateways gateways, Site site) {
        SignedIn signedIn = new SignedIn(gateways.authentication());
        RetrieveMatchUseCase retrieveMatch = new RetrieveMatchUseCase(gateways.matches());
        RetrievePlayerUseCase retrievePlayer = new RetrievePlayerUseCase(gateways.players());
        PlayerCards cards = new PlayerCards(new RetrievePublicProfileUseCase(gateways.users()), retrievePlayer);
        config.routes.get("/matches/{id}", signedIn.with(new MatchEndPoint(retrieveMatch, new RetrieveProfileUseCase(gateways.users()), cards, site)));
        config.routes.get("/matches/{id}/state", signedIn.with(new MatchStateEndPoint(new RetrieveMatchStateUseCase(gateways.matches(), gateways.games()), retrievePlayer)));
        config.routes.get("/matches/{id}/positions", signedIn.with(new PositionsEndPoint(new RetrievePositionsUseCase(gateways.matches(), gateways.games()))));
        config.routes.get("/matches/{id}/scoresheet", signedIn.with(new ScoresheetEndPoint(retrieveMatch, new RetrieveScoresheetUseCase(gateways.matches()))));
        config.routes.post("/matches/{id}/lichess", signedIn.with(new LichessEndPoint(new ExportToLichessUseCase(gateways.matches(), gateways.lichess()))));
        config.routes.post("/matches/{id}/join", signedIn.with(new JoinMatchEndPoint(new JoinMatchUseCase(gateways.matches()))));
        config.routes.post("/matches/{id}/moves", signedIn.with(new MoveEndPoint(new MakeMoveUseCase(gateways.matches()))));
        config.routes.post("/matches/{id}/resignation", signedIn.with(new ResignEndPoint(new ResignMatchUseCase(gateways.matches()))));
    }

    private static void registerProfileIn(JavalinConfig config, Gateways gateways, Site site) {
        SignedIn signedIn = new SignedIn(gateways.authentication());
        ProfileHeaders headers = new ProfileHeaders(new RetrievePlayerProfileUseCase(gateways.users(), gateways.players(), gateways.matches()), site);
        ProfileView view = new ProfileView(new RetrieveProfileUseCase(gateways.users()), headers, site);
        ProfileEndPoint profile = new ProfileEndPoint(view);
        config.routes.get("/players/{nickname}", signedIn.with(new PlayerEndPoint(headers, site)));
        config.routes.get("/profile", signedIn.with(profile));
        config.routes.get("/profile/{panel}", signedIn.with(profile::panel));
        config.routes.post("/profile/edit", signedIn.with(new UpdateProfileEndPoint(new UpdateProfileUseCase(gateways.users()), view)));
        config.routes.post("/profile/email", signedIn.with(new ChangeEmailEndPoint(new ChangeEmailUseCase(gateways.authentication()), view)));
        config.routes.post("/profile/password", signedIn.with(new ChangePasswordEndPoint(new ChangePasswordUseCase(gateways.authentication()), view)));
        config.routes.post("/profile/closure", signedIn.with(new CloseAccountEndPoint(new CloseAccountUseCase(gateways.authentication(), gateways.users()), view)));
    }
}
