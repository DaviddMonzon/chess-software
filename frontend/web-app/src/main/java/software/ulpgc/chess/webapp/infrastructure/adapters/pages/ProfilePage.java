package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.model.Gender;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record ProfilePage(ProfileHeader header, ProfileForm data, String panel, PanelInput input) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String birthDate() {
        return DATE.format(LocalDate.parse(data.birthDate()));
    }

    public String gender() {
        return data.gender().equals(Gender.Female.name()) ? "Mujer" : "Hombre";
    }

    public boolean showsData() {
        return panel.equals("data") || panel.equals("closure");
    }

    public boolean edits() {
        return panel.equals("edit");
    }

    public boolean changesEmail() {
        return panel.equals("email");
    }

    public boolean changesPassword() {
        return panel.equals("password");
    }

    public boolean closes() {
        return panel.equals("closure");
    }

    public boolean own() {
        return true;
    }
}
