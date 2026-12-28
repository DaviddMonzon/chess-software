package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;

public class ChangePasswordUseCase {
    private final AuthenticationGateway authentication;

    public ChangePasswordUseCase(AuthenticationGateway authentication) {
        this.authentication = authentication;
    }

    public String execute(Session session, String password, String newPassword) {
        authentication.changePassword(session.token(), password, newPassword);
        return authentication.logIn(session.nickname(), newPassword);
    }
}
