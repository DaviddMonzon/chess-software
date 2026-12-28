package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.RetrieveProfileUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.ProfileForm;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.ProfilePage;


public class ProfileView {
    private final RetrieveProfileUseCase retrieveProfile;
    private final ProfileHeaders headers;
    private final Site site;

    public ProfileView(RetrieveProfileUseCase retrieveProfile, ProfileHeaders headers, Site site) {
        this.retrieveProfile = retrieveProfile;
        this.headers = headers;
        this.site = site;
    }

    public void show(Context context, Session session, String panel) {
        ProfileForm data = ProfileForm.of(retrieveProfile.execute(session.token()));
        show(context, session, new ProfilePage(headers.of(session.nickname()).orElseThrow(NotFoundResponse::new), data, panel, PanelInput.of(data)));
    }

    public void refuse(Context context, Session session, String panel, PanelInput input) {
        ProfileForm data = ProfileForm.of(retrieveProfile.execute(session.token()));
        show(context.status(400), session, new ProfilePage(headers.of(session.nickname()).orElseThrow(NotFoundResponse::new), data, panel, input));
    }

    private void show(Context context, Session session, ProfilePage page) {
        site.show(context, "profile", session.nickname(), "profile", page);
    }
}
