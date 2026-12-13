package software.ulpgc.chess.authenticationservice.infrastructure.adapters.persistence;

import software.ulpgc.chess.authenticationservice.architecture.model.Session;
import software.ulpgc.chess.authenticationservice.architecture.ports.SessionStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemorySessionStore implements SessionStore {
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    @Override
    public Optional<Session> load(String token) {
        return Optional.ofNullable(sessions.get(token));
    }

    @Override
    public void save(Session session) {
        sessions.put(session.token(), session);
    }

    @Override
    public void delete(String token) {
        sessions.remove(token);
    }

    @Override
    public void deleteByNickname(String nickname) {
        sessions.values().removeIf(session -> session.nickname().equalsIgnoreCase(nickname));
    }
}
