package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.model.Gender;
import software.ulpgc.chess.webapp.architecture.model.Profile;
import software.ulpgc.chess.webapp.architecture.model.PublicProfile;
import software.ulpgc.chess.webapp.architecture.model.SkillLevel;

import java.time.LocalDate;
import java.util.Optional;

public record UserJson(String nickname, String name, String birthDate, String gender, String photoUrl, String skillLevel) {
    public static UserJson of(Profile profile) {
        return new UserJson(profile.nickname(), profile.name(), profile.birthDate().toString(), profile.gender().name(), profile.photoUrl().orElse(null), null);
    }

    public UserJson with(SkillLevel level) {
        return new UserJson(nickname, name, birthDate, gender, photoUrl, level.name());
    }

    public Profile toProfile() {
        return new Profile(nickname, name, LocalDate.parse(birthDate), Gender.valueOf(gender), Optional.ofNullable(photoUrl));
    }

    public PublicProfile toPublicProfile() {
        return new PublicProfile(nickname, name, Optional.ofNullable(photoUrl));
    }
}
