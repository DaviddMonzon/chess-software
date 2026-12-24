package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.GameStatus;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchResult;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Profile;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewaysTest {
    private final Javalin backend = Javalin.create(config -> {
        config.routes.get("/v1/matches/m1", context -> context.result("{\"id\":\"m1\",\"gameId\":\"g1\",\"white\":\"david_ms\",\"createdAt\":\"2026-12-22T18:30:00Z\",\"result\":\"WhiteWins\"}"));
        config.routes.get("/v1/games/g1", context -> context.result("{\"moves\":[{\"from\":\"e7\",\"to\":\"e8\",\"promotion\":\"WhiteQueen\"}],\"board\":{\"e8\":\"WhiteQueen\"},\"turn\":\"Black\",\"status\":\"Checkmate\",\"legalMoves\":[]}"));
        config.routes.get("/v1/games/g1/positions", context -> context.result("[{\"board\":{\"e7\":\"WhitePawn\"},\"turn\":\"White\"},{\"board\":{\"e8\":\"WhiteQueen\"},\"turn\":\"Black\"}]"));
        config.routes.get("/v1/users/current", context -> context.result("{\"nickname\":\"ana\",\"name\":\"Ana\",\"birthDate\":\"2001-05-02\",\"gender\":\"Female\"}"));
        config.routes.get("/v1/players", context -> context.result("[{\"nickname\":\"ana\",\"rating\":1487,\"peakRating\":1500,\"wins\":7,\"draws\":2,\"losses\":8,\"gamesPlayed\":17}]"));
        config.routes.get("/v1/sessions/current", context -> context.status(401).result("{\"error\":\"Invalid or expired session\"}"));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + backend.port(), Duration.ofSeconds(5));

    @AfterEach
    void stopBackend() {
        backend.stop();
    }

    @Test
    void matchWithoutBlackHasNoRival() {
        Match match = new HttpMatchGateway(client).byId("m1").orElseThrow();
        assertEquals(new Match("m1", "g1", "david_ms", Optional.empty(), Instant.parse("2026-12-22T18:30:00Z"), Optional.of(MatchResult.WhiteWins)), match);
    }

    @Test
    void gameKeepsThePromotionOfItsMoves() {
        Game game = new HttpGameGateway(client).byId("g1");
        assertEquals(List.of(new Move("e7", "e8", Optional.of("WhiteQueen"))), game.moves());
        assertEquals(Color.Black, game.turn());
        assertEquals(GameStatus.Checkmate, game.status());
    }

    @Test
    void positionsAreTheBoardsInOrder() {
        assertEquals(List.of(Map.of("e7", "WhitePawn"), Map.of("e8", "WhiteQueen")), new HttpGameGateway(client).positionsOf("g1"));
    }

    @Test
    void profileWithoutPhotoHasNoPhoto() {
        assertEquals(new Profile("ana", "Ana", LocalDate.of(2001, 5, 2), Gender.Female, Optional.empty()), new HttpUserGateway(client).current("t"));
    }

    @Test
    void rankingIsReadAsPlayers() {
        assertEquals(List.of(new Player("ana", 1487, 1500, 7, 2, 8, 17)), new HttpPlayerGateway(client).ranking());
    }

    @Test
    void expiredSessionHasNoNickname() {
        assertEquals(Optional.empty(), new HttpAuthenticationGateway(client).nicknameOf("old"));
    }
}
