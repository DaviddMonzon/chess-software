package software.ulpgc.chess.userservice.architecture.ports;

import software.ulpgc.chess.userservice.architecture.model.User;

import java.util.Optional;

public interface UserStore {
    Optional<User> load(String nickname);

    void save(User user);

    void delete(String nickname);
}
