package software.ulpgc.chess.webapp.architecture.ports;

import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;

import java.util.Optional;

public interface UserGateway {
    void create(String token, Profile profile, SkillLevel skillLevel);

    Profile current(String token);

    Optional<PublicProfile> byNickname(String nickname);

    void update(String token, Profile profile);

    void delete(String token);
}
