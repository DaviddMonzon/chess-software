package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Match;
import software.ulpgc.chess.webapp.architecture.model.MatchState;
import software.ulpgc.chess.webapp.architecture.model.Player;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.PlayerGateway;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveMatchStateUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.MatchStateJson;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MatchStateEndPoint implements SignedInHandler {
    private final RetrieveMatchStateUseCase useCase;
    private final PlayerGateway players;

    public MatchStateEndPoint(RetrieveMatchStateUseCase useCase, PlayerGateway players) {
        this.useCase = useCase;
        this.players = players;
    }

    @Override
    public void handle(Context context, Session session) {
        MatchState state = useCase.execute(context.pathParam("id")).orElseThrow(NotFoundResponse::new);
        Optional<Color> viewer = state.match().colorOf(session.nickname());
        Json.answer(context, MatchStateJson.of(state, viewer, state.match().isFinished() ? ratingsOf(state.match()) : null));
    }

    private Map<String, Integer> ratingsOf(Match match) {
        return Stream.concat(Stream.of(match.white()), match.black().stream()).map(players::byNickname).flatMap(Optional::stream)
                .collect(Collectors.toMap(Player::nickname, Player::rating, (first, _) -> first));
    }
}
