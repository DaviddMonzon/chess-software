package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserDtoTest {
    private final User judit = new User("Judit_P", "Judit", LocalDate.of(1976, 7, 23), Gender.Female, Optional.of("https://example.com/judit.png"));
    private final UserDto juditDto = new UserDto("Judit_P", "Judit", "1976-07-23", "Female", "https://example.com/judit.png");

    @Test
    void userIsConvertedToDto() {
        assertEquals(juditDto, UserDto.of(judit));
    }

    @Test
    void dtoIsConvertedToUser() {
        assertEquals(judit, juditDto.toUser());
    }

    @Test
    void withNicknameReplacesOnlyTheNickname() {
        assertEquals(new UserDto("Judit_P", "Judit", "1976-07-23", "Female", null), new UserDto("Other", "Judit", "1976-07-23", "Female", null).withNickname("Judit_P"));
    }

    @Test
    void missingPhotoBecomesEmpty() {
        assertEquals(Optional.empty(), new UserDto("Judit_P", "Judit", "1976-07-23", "Female", null).toUser().photoUrl());
    }

    @Test
    void blankPhotoBecomesEmpty() {
        assertEquals(Optional.empty(), new UserDto("Judit_P", "Judit", "1976-07-23", "Female", " ").toUser().photoUrl());
    }

    @Test
    void missingNameIsRejected() {
        assertEquals("Missing name", messageOf(new UserDto("Judit_P", null, "1976-07-23", "Female", null)));
    }

    @Test
    void missingGenderIsRejected() {
        assertEquals("Missing gender", messageOf(new UserDto("Judit_P", "Judit", "1976-07-23", null, null)));
    }

    @Test
    void missingNicknameIsRejected() {
        assertEquals("Missing nickname", messageOf(new UserDto(null, "Judit", "1976-07-23", "Female", null)));
    }

    @Test
    void missingBirthDateIsRejected() {
        assertEquals("Missing birthDate", messageOf(new UserDto("Judit_P", "Judit", null, "Female", null)));
    }

    @Test
    void invalidBirthDateIsRejected() {
        assertEquals("Invalid birthDate: 23/07/1976", messageOf(new UserDto("Judit_P", "Judit", "23/07/1976", "Female", null)));
    }

    @Test
    void invalidGenderIsRejected() {
        assertEquals("Invalid gender: Woman", messageOf(new UserDto("Judit_P", "Judit", "1976-07-23", "Woman", null)));
    }

    private static String messageOf(UserDto dto) {
        return assertThrows(IllegalArgumentException.class, dto::toUser).getMessage();
    }
}
