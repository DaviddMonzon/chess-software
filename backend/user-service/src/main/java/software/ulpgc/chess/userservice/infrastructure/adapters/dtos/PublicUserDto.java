package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import software.ulpgc.chess.userservice.architecture.model.User;

public record PublicUserDto(String nickname, String name, String photoUrl) {
    public static PublicUserDto of(User user) {
        return new PublicUserDto(user.nickname(), user.name(), user.photoUrl().orElse(null));
    }
}
