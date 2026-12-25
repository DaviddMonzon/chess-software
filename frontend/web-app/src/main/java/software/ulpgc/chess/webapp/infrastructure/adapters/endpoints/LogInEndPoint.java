package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.LogInPage;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RefusalText;

public class LogInEndPoint implements Handler {
    private final AuthenticationGateway authentication;
    private final Site site;

    public LogInEndPoint(AuthenticationGateway authentication, Site site) {
        this.authentication = authentication;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        site.show(context, "login", "Iniciar sesión", "", new LogInPage("", ""));
    }

    public void logIn(Context context) {
        Form form = new Form(context.formParamMap());
        if (form.get("login").isEmpty() || form.secret("password").isEmpty()) refuse(context, form, "Escribe tu nickname o correo y tu contraseña.");
        else attempt(context, form);
    }

    private void attempt(Context context, Form form) {
        try {
            SessionCookie.start(context, authentication.logIn(form.get("login"), form.secret("password")));
            context.redirect("/rooms", HttpStatus.SEE_OTHER);
        } catch (RefusedException e) {
            refuse(context, form, RefusalText.of(e.refusal()));
        }
    }

    private void refuse(Context context, Form form, String error) {
        site.show(context.status(400), "login", "Iniciar sesión", "", new LogInPage(form.get("login"), error));
    }
}
