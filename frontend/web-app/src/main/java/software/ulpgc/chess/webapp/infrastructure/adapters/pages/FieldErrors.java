package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.Map;

import static java.util.Map.entry;

public class FieldErrors {
    private static final Map<Refusal, String> FIELDS = Map.ofEntries(
            entry(Refusal.ACCOUNT_EXISTS, "nickname"), entry(Refusal.INVALID_NICKNAME, "nickname"),
            entry(Refusal.EMAIL_IN_USE, "email"), entry(Refusal.INVALID_EMAIL, "email"),
            entry(Refusal.INVALID_PASSWORD, "newPassword"), entry(Refusal.PASSWORD_IS_NICKNAME, "newPassword"),
            entry(Refusal.MISSING_NAME, "name"), entry(Refusal.INVALID_BIRTH_DATE, "birthDate"), entry(Refusal.INVALID_PHOTO_URL, "photoUrl"),
            entry(Refusal.INCORRECT_PASSWORD, "password"), entry(Refusal.INVALID_CREDENTIALS, "password"));

    public static Map<String, String> of(RefusedException e) {
        if (!FIELDS.containsKey(e.refusal())) throw e;
        return Map.of(FIELDS.get(e.refusal()), RefusalText.of(asField(e.refusal())));
    }

    private static Refusal asField(Refusal refusal) {
        return refusal == Refusal.INVALID_CREDENTIALS ? Refusal.INCORRECT_PASSWORD : refusal;
    }

    public static Map<String, String> attempt(Runnable request) {
        try {
            request.run();
            return Map.of();
        } catch (RefusedException e) {
            return of(e);
        }
    }
}
