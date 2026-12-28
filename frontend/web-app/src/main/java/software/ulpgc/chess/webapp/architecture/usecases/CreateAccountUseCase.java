package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Registration;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

public class CreateAccountUseCase {
    private final AuthenticationGateway authentication;
    private final UserGateway users;

    public CreateAccountUseCase(AuthenticationGateway authentication, UserGateway users) {
        this.authentication = authentication;
        this.users = users;
    }

    public String execute(Registration registration) {
        String token = sessionOf(registration);
        users.create(token, registration.profile(), registration.skillLevel());
        return token;
    }

    private String sessionOf(Registration registration) {
        try {
            authentication.createAccount(registration.nickname(), registration.email(), registration.password());
            return authentication.logIn(registration.nickname(), registration.password());
        } catch (RefusedException e) {
            if (e.refusal() != Refusal.AccountExists) throw e;
            return resumedSessionOf(registration, e);
        }
    }

    private String resumedSessionOf(Registration registration, RefusedException taken) {
        try {
            return authentication.logIn(registration.nickname(), registration.password());
        } catch (RefusedException e) {
            throw taken;
        }
    }
}
