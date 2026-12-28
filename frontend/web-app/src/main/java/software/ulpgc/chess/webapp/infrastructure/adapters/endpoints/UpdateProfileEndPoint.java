package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.UpdateProfileUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.ProfileForm;

import java.util.Map;

public class UpdateProfileEndPoint implements SignedInHandler {
    private final UpdateProfileUseCase updateProfile;
    private final ProfileView view;

    public UpdateProfileEndPoint(UpdateProfileUseCase updateProfile, ProfileView view) {
        this.updateProfile = updateProfile;
        this.view = view;
    }

    @Override
    public void handle(Context context, Session session) {
        ProfileForm form = ProfileForm.of(new Form(context.formParamMap()));
        Map<String, String> errors = form.validate().isEmpty() ? FieldErrors.attempt(() -> updateProfile.execute(session.token(), form.toProfile(session.nickname()))) : form.validate();
        if (errors.isEmpty()) context.redirect("/profile", HttpStatus.SEE_OTHER);
        else view.refuse(context, session, "edit", new PanelInput(form, "", errors));
    }
}
