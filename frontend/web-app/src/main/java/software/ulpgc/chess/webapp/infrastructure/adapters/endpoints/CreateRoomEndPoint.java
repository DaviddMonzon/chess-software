package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.CreateRoomUseCase;

public class CreateRoomEndPoint implements SignedInHandler {
    private final CreateRoomUseCase createRoom;

    public CreateRoomEndPoint(CreateRoomUseCase createRoom) {
        this.createRoom = createRoom;
    }

    @Override
    public void handle(Context context, Session session) {
        context.redirect("/matches/" + createRoom.execute(session.token()), HttpStatus.SEE_OTHER);
    }
}
