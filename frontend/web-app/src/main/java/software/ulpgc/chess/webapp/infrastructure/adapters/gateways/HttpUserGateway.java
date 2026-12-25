package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;
import software.ulpgc.chess.webapp.architecture.ports.UserGateway;

import java.net.URLEncoder;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpUserGateway implements UserGateway {
    private final ServiceClient client;

    public HttpUserGateway(ServiceClient client) {
        this.client = client;
    }

    @Override
    public void create(String token, Profile profile, SkillLevel skillLevel) {
        client.post("/v1/users", UserJson.of(profile).with(skillLevel), token);
    }

    @Override
    public Profile current(String token) {
        return client.<UserJson>read(client.get("/v1/users/current", token), UserJson.class).toProfile();
    }

    @Override
    public Optional<PublicProfile> byNickname(String nickname) {
        return client.find("/v1/users/" + URLEncoder.encode(nickname, UTF_8)).map(body -> client.<UserJson>read(body, UserJson.class).toPublicProfile());
    }

    @Override
    public void update(String token, Profile profile) {
        client.put("/v1/users/current", UserJson.of(profile), token);
    }

    @Override
    public void delete(String token) {
        client.delete("/v1/users/current", token);
    }
}
