package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.usecases.CloseAccountUseCase;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FieldErrors;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Form;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.PanelInput;

import java.util.Map;

public class CloseAccountEndPoint implements SignedInHandler {
    private final CloseAccountUseCase useCase;
    private final ProfileView view;

    public CloseAccountEndPoint(CloseAccountUseCase useCase, ProfileView view) {
        this.useCase = useCase;
        this.view = view;
    }

    @Override
    public void handle(Context context, Session session) {
        String password = new Form(context.formParamMap()).secret("password");
        Map<String, String> errors = password.isEmpty() ? Map.of("password", "Escribe tu contraseña.") : FieldErrors.attempt(() -> useCase.execute(session, password));
        if (errors.isEmpty()) leave(context);
        else view.refuse(context, session, "closure", new PanelInput(null, "", errors));
    }

    private static void leave(Context context) {
        SessionCookie.end(context);
        context.redirect("/login", HttpStatus.SEE_OTHER);
    }
}
