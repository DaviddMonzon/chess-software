package software.ulpgc.chess.authenticationservice.architecture.usecases;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;

public class FakePasswordHasher implements PasswordHasher {
    @Override
    public String hash(Password password) {
        return "fake:" + password.value();
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        return passwordHash.equals("fake:" + password);
    }
}
