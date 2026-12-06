package software.ulpgc.chess.authenticationservice.architecture.ports;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;

public interface PasswordHasher {
    String hash(Password password);

    boolean matches(String password, String passwordHash);
}
