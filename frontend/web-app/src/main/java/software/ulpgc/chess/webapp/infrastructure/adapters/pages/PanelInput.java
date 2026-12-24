package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.util.Map;

public record PanelInput(ProfileForm form, String email, Map<String, String> errors) {
    public static PanelInput of(ProfileForm form) {
        return new PanelInput(form, "", Map.of());
    }
}
