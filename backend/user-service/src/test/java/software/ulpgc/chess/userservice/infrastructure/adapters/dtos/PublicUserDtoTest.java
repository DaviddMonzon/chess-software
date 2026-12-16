package software.ulpgc.chess.userservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.userservice.architecture.model.Gender;
import software.ulpgc.chess.userservice.architecture.model.User;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PublicUserDtoTest {
    @Test
    void publicProfileHidesBirthDateAndGender() {
        User judit = new User("Judit_P", "Judit", LocalDate.of(1976, 7, 23), Gender.Female, Optional.of("https://example.com/judit.png"));
        assertEquals(new PublicUserDto("Judit_P", "Judit", "https://example.com/judit.png"), PublicUserDto.of(judit));
    }

    @Test
    void missingPhotoIsEmpty() {
        User judit = new User("Judit_P", "Judit", LocalDate.of(1976, 7, 23), Gender.Female, Optional.empty());
        assertEquals(new PublicUserDto("Judit_P", "Judit", null), PublicUserDto.of(judit));
    }
}
