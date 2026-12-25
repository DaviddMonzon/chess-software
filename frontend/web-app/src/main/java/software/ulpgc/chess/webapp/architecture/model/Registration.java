package software.ulpgc.chess.webapp.architecture.model;

public record Registration(String nickname, String email, String password, Profile profile, SkillLevel skillLevel) {
}
