package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PublicProfilePage;

public class PlayerEndPoint implements SignedInHandler {
    private final ProfileHeaders headers;
    private final Site site;

    public PlayerEndPoint(ProfileHeaders headers, Site site) {
        this.headers = headers;
        this.site = site;
    }

    @Override
    public void handle(Context context, Session session) {
        String nickname = context.pathParam("nickname");
        if (nickname.equalsIgnoreCase(session.nickname())) context.redirect("/profile", HttpStatus.SEE_OTHER);
        else site.show(context, "player", nickname, "", new PublicProfilePage(headers.of(nickname).orElseThrow(NotFoundResponse::new)));
    }
}
