package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class LogOutUseCase {
    private final SessionStore sessions;
    private final RetrieveSessionUseCase retrieveSession;

    public LogOutUseCase(SessionStore sessions) {
        this.sessions = sessions;
        this.retrieveSession = new RetrieveSessionUseCase(sessions);
    }

    public void execute(String token) {
        retrieveSession.execute(token);
        sessions.delete(token);
    }
}
