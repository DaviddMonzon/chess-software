package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class RetrieveSessionUseCase {
    private final SessionStore sessions;

    public RetrieveSessionUseCase(SessionStore sessions) {
        this.sessions = sessions;
    }

    public Session execute(String token) {
        return sessions.load(token).filter(session -> !session.isExpired()).orElseThrow(InvalidSessionException::new);
    }
}
