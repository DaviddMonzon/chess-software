package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;

import java.util.Map;

public class ChangeEmailEndPoint implements SignedInHandler {
    private final AuthenticationGateway authentication;
    private final ProfileView view;

    public ChangeEmailEndPoint(AuthenticationGateway authentication, ProfileView view) {
        this.authentication = authentication;
        this.view = view;
    }

    @Override
    public void handle(Context context, Session session) {
        Form form = new Form(context.formParamMap());
        Map<String, String> errors = form.get("email").isEmpty() ? Map.of("email", "Escribe el correo nuevo.")
                : FieldErrors.attempt(() -> authentication.changeEmail(session.token(), form.secret("password"), form.get("email")));
        if (errors.isEmpty()) context.redirect("/profile", HttpStatus.SEE_OTHER);
        else view.refuse(context, session, "email", new PanelInput(null, form.get("email"), errors));
    }
}
