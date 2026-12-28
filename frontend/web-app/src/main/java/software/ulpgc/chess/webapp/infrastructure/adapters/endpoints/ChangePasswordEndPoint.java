package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.ChangePasswordUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;

import java.util.Map;

public class ChangePasswordEndPoint implements SignedInHandler {
    private final ChangePasswordUseCase changePassword;
    private final ProfileView view;

    public ChangePasswordEndPoint(ChangePasswordUseCase changePassword, ProfileView view) {
        this.changePassword = changePassword;
        this.view = view;
    }

    @Override
    public void handle(Context context, Session session) {
        Form form = new Form(context.formParamMap());
        Map<String, String> errors = validate(form).isEmpty() ? FieldErrors.attempt(() -> change(context, session, form)) : validate(form);
        if (errors.isEmpty()) context.redirect("/profile", HttpStatus.SEE_OTHER);
        else view.refuse(context, session, "password", new PanelInput(null, "", errors));
    }

    private void change(Context context, Session session, Form form) {
        SessionCookie.start(context, changePassword.execute(session, form.secret("password"), form.secret("newPassword")));
    }

    private static Map<String, String> validate(Form form) {
        if (form.secret("newPassword").equals(form.secret("password"))) return Map.of("newPassword", "Tiene que ser distinta de la actual.");
        if (!form.secret("repeatPassword").equals(form.secret("newPassword"))) return Map.of("repeatPassword", "No coincide con la contraseña nueva.");
        return Map.of();
    }
}
