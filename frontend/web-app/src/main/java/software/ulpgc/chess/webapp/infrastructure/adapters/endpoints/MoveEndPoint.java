package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Move;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.MakeMoveUseCase;

import java.util.Optional;

public class MoveEndPoint implements SignedInHandler {
    private final MakeMoveUseCase makeMove;

    public MoveEndPoint(MakeMoveUseCase makeMove) {
        this.makeMove = makeMove;
    }

    @Override
    public void handle(Context context, Session session) {
        Json.read(context, MoveRequest.class).filter(MoveRequest::isComplete)
                .ifPresentOrElse(body -> Json.attempt(context, () -> makeMove.execute(session.token(), context.pathParam("id"), body.move())),
                        () -> Json.refuse(context, 400, "Falta la casilla de origen o la de destino."));
    }

    private record MoveRequest(String from, String to, String promotion) {
        boolean isComplete() {
            return from != null && to != null;
        }

        Move move() {
            return new Move(from, to, Optional.ofNullable(promotion));
        }
    }
}
