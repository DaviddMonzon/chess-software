package software.ulpgc.chess.webapp.architecture.ports;

import java.util.Optional;

public interface AuthenticationGateway {
    void createAccount(String nickname, String email, String password);

    String logIn(String login, String password);

    Optional<String> nicknameOf(String token);

    void logOut(String token);

    void changePassword(String token, String currentPassword, String newPassword);

    void changeEmail(String token, String password, String email);

    void close(String token, String password);
}
