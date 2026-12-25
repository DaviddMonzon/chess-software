package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import java.util.Map;

public record SignUpPage(SignUpForm form, Map<String, String> errors) {
}
