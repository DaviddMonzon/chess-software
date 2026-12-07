package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

public class LogOutUseCase {
    private final SessionStore sessions;

    public LogOutUseCase(SessionStore sessions) {
        this.sessions = sessions;
    }

    public void execute(String token) {
        sessions.delete(token);
    }
}
