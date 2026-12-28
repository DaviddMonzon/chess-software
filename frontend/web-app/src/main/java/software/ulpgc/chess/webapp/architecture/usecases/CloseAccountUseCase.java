package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

public class CloseAccountUseCase {
    private final AuthenticationGateway authentication;
    private final UserGateway users;

    public CloseAccountUseCase(AuthenticationGateway authentication, UserGateway users) {
        this.authentication = authentication;
        this.users = users;
    }

    public void execute(Session session, String password) {
        authentication.logOut(authentication.logIn(session.nickname(), password));
        deleteProfileOf(session);
        authentication.close(session.token(), password);
    }

    private void deleteProfileOf(Session session) {
        try {
            users.delete(session.token());
        } catch (RefusedException e) {
            if (e.refusal() != Refusal.NotFound) throw e;
        }
    }
}
