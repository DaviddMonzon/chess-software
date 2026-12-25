package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.usecases.CreateAccountUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.SignUpForm;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.SignUpPage;

import java.util.Map;

public class SignUpEndPoint implements Handler {
    private final CreateAccountUseCase useCase;
    private final Site site;

    public SignUpEndPoint(CreateAccountUseCase useCase, Site site) {
        this.useCase = useCase;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        show(context, SignUpForm.empty(), Map.of());
    }

    public void signUp(Context context) {
        SignUpForm form = SignUpForm.of(new Form(context.formParamMap()));
        if (form.validate().isEmpty()) attempt(context, form);
        else show(context.status(400), form, form.validate());
    }

    private void attempt(Context context, SignUpForm form) {
        try {
            SessionCookie.start(context, useCase.execute(form.toRegistration()));
            context.redirect("/rooms", HttpStatus.SEE_OTHER);
        } catch (RefusedException e) {
            show(context.status(400), form, FieldErrors.of(e));
        }
    }

    private void show(Context context, SignUpForm form, Map<String, String> errors) {
        site.show(context, "signup", "Crear cuenta", "", new SignUpPage(form, errors));
    }
}
