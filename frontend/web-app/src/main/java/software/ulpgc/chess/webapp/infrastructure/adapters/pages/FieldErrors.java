package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.Map;

import static java.util.Map.entry;

public class FieldErrors {
    private static final Map<Refusal, String> FIELDS = Map.ofEntries(
            entry(Refusal.AccountExists, "nickname"), entry(Refusal.InvalidNickname, "nickname"),
            entry(Refusal.EmailInUse, "email"), entry(Refusal.InvalidEmail, "email"),
            entry(Refusal.InvalidPassword, "newPassword"), entry(Refusal.PasswordIsNickname, "newPassword"),
            entry(Refusal.MissingName, "name"), entry(Refusal.InvalidBirthDate, "birthDate"), entry(Refusal.InvalidPhotoUrl, "photoUrl"),
            entry(Refusal.IncorrectPassword, "password"), entry(Refusal.InvalidCredentials, "password"));

    public static Map<String, String> of(RefusedException e) {
        if (!FIELDS.containsKey(e.refusal())) throw e;
        return Map.of(FIELDS.get(e.refusal()), RefusalText.of(asField(e.refusal())));
    }

    private static Refusal asField(Refusal refusal) {
        return refusal == Refusal.InvalidCredentials ? Refusal.IncorrectPassword : refusal;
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
