package software.ulpgc.chess.gameservice.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.gameservice.architecture.model.notation.Scoresheet;
import software.ulpgc.chess.gameservice.architecture.usecases.RetrieveScoresheetUseCase;
import software.ulpgc.chess.gameservice.infrastructure.adapters.pgn.PgnScoresheetSerializer;

import java.time.LocalDate;
import java.util.Optional;

public class RetrieveScoresheetEndPoint implements Handler {
    private final RetrieveScoresheetUseCase useCase;

    public RetrieveScoresheetEndPoint(RetrieveScoresheetUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType("application/x-chess-pgn").result(new PgnScoresheetSerializer().serialize(scoresheetOf(context)));
    }

    private Scoresheet scoresheetOf(Context context) {
        Scoresheet untagged = useCase.execute(context.pathParam("id"));
        Scoresheet withWhite = parameter(context, "white").map(untagged::withWhite).orElse(untagged);
        Scoresheet withBlack = parameter(context, "black").map(withWhite::withBlack).orElse(withWhite);
        return parameter(context, "date").map(LocalDate::parse).map(withBlack::withDate).orElse(withBlack);
    }

    private static Optional<String> parameter(Context context, String name) {
        return Optional.ofNullable(context.queryParam(name));
    }
}
