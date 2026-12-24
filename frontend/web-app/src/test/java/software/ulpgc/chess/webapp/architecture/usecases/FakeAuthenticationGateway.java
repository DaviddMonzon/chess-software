package software.ulpgc.chess.webapp.architecture.usecases;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.Optional;

public record FakeAuthenticationGateway(FakeBackend backend) implements AuthenticationGateway {
    @Override
    public void createAccount(String nickname, String email, String password) {
        if (backend.passwords.containsKey(nickname)) throw new RefusedException(Refusal.ACCOUNT_EXISTS, "Account already exists: " + nickname);
        backend.calls.add("create account " + nickname);
        backend.passwords.put(nickname, password);
    }

    @Override
    public String logIn(String login, String password) {
        if (!password.equals(backend.passwords.get(login))) throw new RefusedException(Refusal.INVALID_CREDENTIALS, "Invalid credentials");
        String token = "token-" + login + "-" + backend.sessions.size();
        backend.sessions.put(token, login);
        return token;
    }

    @Override
    public Optional<String> nicknameOf(String token) {
        return Optional.ofNullable(backend.sessions.get(token));
    }

    @Override
    public void logOut(String token) {
        backend.sessions.remove(token);
    }

    @Override
    public void changePassword(String token, String currentPassword, String newPassword) {
        confirm(token, currentPassword);
        backend.passwords.put(backend.sessions.get(token), newPassword);
    }

    @Override
    public void changeEmail(String token, String password, String email) {
        confirm(token, password);
        backend.calls.add("change email " + email);
    }

    @Override
    public void close(String token, String password) {
        confirm(token, password);
        backend.calls.add("close account " + backend.sessions.get(token));
        backend.passwords.remove(backend.sessions.remove(token));
    }

    private void confirm(String token, String password) {
        if (!password.equals(backend.passwords.get(backend.sessions.get(token)))) throw new RefusedException(Refusal.INCORRECT_PASSWORD, "Incorrect password");
    }
}
