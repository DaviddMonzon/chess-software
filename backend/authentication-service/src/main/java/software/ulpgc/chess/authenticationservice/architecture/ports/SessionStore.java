package software.ulpgc.chess.authenticationservice.architecture.ports;

import software.ulpgc.chess.authenticationservice.architecture.model.Session;

import java.util.Optional;

public interface SessionStore {
    Optional<Session> load(String token);

    void save(Session session);

    void delete(String token);

    void deleteByNickname(String nickname);
}
