package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Color;
import software.ulpgc.chess.webapp.architecture.model.Game;
import software.ulpgc.chess.webapp.architecture.model.MatchState;
import software.ulpgc.chess.webapp.architecture.model.Move;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record MatchStateJson(boolean waiting, String black, String turn, String status, Map<String, String> board, List<MoveView> legalMoves,
                             MoveView lastMove, List<String> moves, Ending ending, Map<String, Integer> ratings) {
    public static MatchStateJson of(MatchState state, Optional<Color> viewer, Map<String, Integer> ratings) {
        Game game = state.game();
        return new MatchStateJson(state.match().isWaiting(), state.match().black().orElse(null), game.turn().name(), game.status().name(), game.board(),
                legalMovesOf(state, viewer), game.moves().isEmpty() ? null : MoveView.of(game.moves().getLast()), state.sanMoves(),
                state.match().result().map(result -> Ending.of(new EndingText(result, game.status(), viewer))).orElse(null), ratings);
    }

    private static List<MoveView> legalMovesOf(MatchState state, Optional<Color> viewer) {
        boolean playable = !state.match().isFinished() && !state.match().isWaiting() && viewer.filter(state.game().turn()::equals).isPresent();
        return playable ? state.game().legalMoves().stream().map(MoveView::of).toList() : List.of();
    }

    public record MoveView(String from, String to, String promotion) {
        public static MoveView of(Move move) {
            return new MoveView(move.from(), move.to(), move.promotion().orElse(null));
        }
    }

    public record Ending(String reason, String title, String summary) {
        public static Ending of(EndingText text) {
            return new Ending(text.reason(), text.title(), text.summary());
        }
    }
}
