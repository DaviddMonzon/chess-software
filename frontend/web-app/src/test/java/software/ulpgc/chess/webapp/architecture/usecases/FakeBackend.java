package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.GameGateway;
import software.ulpgc.chess.webapp.architecture.ports.MatchGateway;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeBackend {
    public static final Instant CREATED = Instant.parse("2026-12-22T18:30:00Z");
    public final Map<String, String> passwords = new HashMap<>();
    public final Map<String, String> sessions = new HashMap<>();
    public final Map<String, Profile> profiles = new HashMap<>();
    public final Map<String, Player> players = new HashMap<>();
    public final List<Match> matches = new ArrayList<>();
    public final Map<String, Game> games = new HashMap<>();
    public final List<String> calls = new ArrayList<>();

    public static Game initialGame(List<Move> moves) {
        return new Game(moves, Map.of("e2", "WhitePawn", "e7", "BlackPawn"), Color.White, GameStatus.Ongoing, List.of(new Move("e2", "e4", Optional.empty())));
    }

    public void register(String nickname, Profile profile, int rating) {
        passwords.put(nickname, "una-clave-bastante-larga");
        sessions.put("token-" + nickname, nickname);
        profiles.put(nickname, profile);
        players.put(nickname, new Player(nickname, rating, rating, 0, 0, 0, 0));
    }

    public AuthenticationGateway authentication() {
        return new FakeAuthenticationGateway(this);
    }

    public UserGateway users() {
        return new UserGateway() {
            public void create(String token, Profile profile, SkillLevel level) {
                calls.add("create profile " + profile.nickname());
                if (profile.name().equals("Rechazado")) throw new RefusedException(Refusal.MissingName, "Missing name");
                profiles.put(profile.nickname(), profile);
                players.put(profile.nickname(), new Player(profile.nickname(), level.rating(), level.rating(), 0, 0, 0, 0));
            }

            public Profile current(String token) {
                return profiles.get(sessions.get(token));
            }

            public Optional<PublicProfile> byNickname(String nickname) {
                return Optional.ofNullable(profiles.get(nickname)).map(profile -> new PublicProfile(profile.nickname(), profile.name(), profile.photoUrl()));
            }

            public void update(String token, Profile profile) {
                profiles.put(sessions.get(token), profile);
            }

            public void delete(String token) {
                calls.add("delete profile " + sessions.get(token));
                if (profiles.remove(sessions.get(token)) == null) throw new RefusedException(Refusal.NotFound, "User not found");
            }
        };
    }

    public PlayerGateway players() {
        return new PlayerGateway() {
            public List<Player> ranking() {
                return players.values().stream().filter(player -> player.gamesPlayed() > 0).sorted((first, second) -> second.rating() - first.rating()).toList();
            }

            public Optional<Player> byNickname(String nickname) {
                return Optional.ofNullable(players.get(nickname));
            }
        };
    }

    public MatchGateway matches() {
        return new FakeMatchGateway(this);
    }

    public GameGateway games() {
        return new GameGateway() {
            public Game byId(String id) {
                return games.get(id);
            }

            public List<Map<String, String>> positionsOf(String id) {
                return List.of(Map.of("e2", "WhitePawn"), Map.of("e4", "WhitePawn"));
            }
        };
    }
}
