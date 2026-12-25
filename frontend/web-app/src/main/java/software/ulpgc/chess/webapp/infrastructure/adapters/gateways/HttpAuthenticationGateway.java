package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.Map;
import java.util.Optional;

public class HttpAuthenticationGateway implements AuthenticationGateway {
    private final ServiceClient client;

    public HttpAuthenticationGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public void createAccount(String nickname, String email, String password) {
        client.post("/v1/accounts", Map.of("nickname", nickname, "email", email, "password", password));
    }

    @Override
    public String logIn(String login, String password) {
        return client.<TokenJson>read(client.post("/v1/sessions", Map.of("login", login, "password", password)), TokenJson.class).token();
    }

    @Override
    public Optional<String> nicknameOf(String token) {
        try {
            return Optional.of(client.<NicknameJson>read(client.get("/v1/sessions/current", token), NicknameJson.class).nickname());
        } catch (RefusedException e) {
            if (e.refusal() == Refusal.INVALID_SESSION) return Optional.empty();
            throw e;
        }
    }

    @Override
    public void logOut(String token) {
        client.delete("/v1/sessions/current", token);
    }

    @Override
    public void changePassword(String token, String currentPassword, String newPassword) {
        client.put("/v1/accounts/current/password", Map.of("currentPassword", currentPassword, "newPassword", newPassword), token);
    }

    @Override
    public void changeEmail(String token, String password, String email) {
        client.put("/v1/accounts/current/email", Map.of("password", password, "email", email), token);
    }

    @Override
    public void close(String token, String password) {
        client.post("/v1/accounts/current/closure", Map.of("password", password), token);
    }

    private record TokenJson(String token) {
    }

    private record NicknameJson(String nickname) {
    }
}
