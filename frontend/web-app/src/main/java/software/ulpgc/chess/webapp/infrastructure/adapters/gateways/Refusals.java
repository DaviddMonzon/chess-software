package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import software.ulpgc.chess.webapp.architecture.ports.BackendException;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Map.entry;

public class Refusals {
    private static final List<Map.Entry<String, Refusal>> BY_ERROR = List.of(
            entry("Invalid credentials", Refusal.INVALID_CREDENTIALS), entry("Invalid or expired session", Refusal.INVALID_SESSION),
            entry("Incorrect password", Refusal.INCORRECT_PASSWORD), entry("Account already exists", Refusal.ACCOUNT_EXISTS),
            entry("User already exists", Refusal.ACCOUNT_EXISTS),
            entry("Email already in use", Refusal.EMAIL_IN_USE), entry("Invalid nickname", Refusal.INVALID_NICKNAME),
            entry("Invalid email", Refusal.INVALID_EMAIL), entry("Password must be", Refusal.INVALID_PASSWORD),
            entry("Password must not be the nickname", Refusal.PASSWORD_IS_NICKNAME), entry("Missing name", Refusal.MISSING_NAME),
            entry("Invalid birth", Refusal.INVALID_BIRTH_DATE), entry("Invalid photo URL", Refusal.INVALID_PHOTO_URL),
            entry("Match not found", Refusal.MATCH_NOT_FOUND), entry("Match already has an opponent", Refusal.MATCH_FULL),
            entry("Cannot join your own match", Refusal.OWN_MATCH), entry("Match is awaiting opponent", Refusal.AWAITING_OPPONENT),
            entry("Not a player of this match", Refusal.NOT_A_PLAYER), entry("Not your turn", Refusal.NOT_YOUR_TURN),
            entry("Illegal move", Refusal.ILLEGAL_MOVE),
            entry("No piece at", Refusal.ILLEGAL_MOVE), entry("Invalid promotion", Refusal.ILLEGAL_MOVE), entry("Game is over", Refusal.GAME_OVER));

    public static RuntimeException of(int status, ErrorJson error) {
        String message = Optional.ofNullable(error.error()).orElse("");
        return BY_ERROR.stream().filter(entry -> message.startsWith(entry.getKey())).findFirst()
                .<RuntimeException>map(entry -> new RefusedException(entry.getValue(), message))
                .orElseGet(() -> status == 404 ? new RefusedException(Refusal.NOT_FOUND, message) : new BackendException("Rejected: " + message, null));
    }
}
