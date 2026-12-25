package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Session;

import java.util.Set;

public class ProfileEndPoint implements SignedInHandler {
    private static final Set<String> PANELS = Set.of("edit", "email", "password", "closure");
    private final ProfileView view;

    public ProfileEndPoint(ProfileView view) {
        this.view = view;
    }

    @Override
    public void handle(Context context, Session session) {
        view.show(context, session, "data");
    }

    public void panel(Context context, Session session) {
        if (!PANELS.contains(context.pathParam("panel"))) throw new NotFoundResponse();
        view.show(context, session, context.pathParam("panel"));
    }
}
