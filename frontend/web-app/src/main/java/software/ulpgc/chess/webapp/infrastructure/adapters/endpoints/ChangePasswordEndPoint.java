package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;

import java.util.Map;

public class ChangePasswordEndPoint implements SignedInHandler {
    private final AuthenticationGateway authentication;
    private final ProfileView view;

    public ChangePasswordEndPoint(AuthenticationGateway authentication, ProfileView view) {
        this.authentication = authentication;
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
        authentication.changePassword(session.token(), form.secret("password"), form.secret("newPassword"));
        SessionCookie.start(context, authentication.logIn(session.nickname(), form.secret("newPassword")));
    }

    private static Map<String, String> validate(Form form) {
        if (form.secret("newPassword").equals(form.secret("password"))) return Map.of("newPassword", "Tiene que ser distinta de la actual.");
        if (!form.secret("repeatPassword").equals(form.secret("newPassword"))) return Map.of("repeatPassword", "No coincide con la contraseña nueva.");
        return Map.of();
    }
}
