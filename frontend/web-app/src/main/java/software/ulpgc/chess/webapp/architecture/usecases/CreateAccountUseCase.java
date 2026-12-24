package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Registration;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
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
        authentication.createAccount(registration.nickname(), registration.email(), registration.password());
        String token = authentication.logIn(registration.nickname(), registration.password());
        try {
            users.create(token, registration.profile(), registration.skillLevel());
            return token;
        } catch (RefusedException e) {
            authentication.close(token, registration.password());
            throw e;
        }
    }
}
