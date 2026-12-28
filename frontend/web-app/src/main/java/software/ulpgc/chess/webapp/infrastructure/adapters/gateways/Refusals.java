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
            entry("Invalid credentials", Refusal.InvalidCredentials), entry("Invalid or expired session", Refusal.InvalidSession),
            entry("Incorrect password", Refusal.IncorrectPassword), entry("Account already exists", Refusal.AccountExists),
            entry("User already exists", Refusal.AccountExists),
            entry("Email already in use", Refusal.EmailInUse), entry("Invalid nickname", Refusal.InvalidNickname),
            entry("Invalid email", Refusal.InvalidEmail), entry("Password must be", Refusal.InvalidPassword),
            entry("Password must not be the nickname", Refusal.PasswordIsNickname), entry("Missing name", Refusal.MissingName),
            entry("Invalid birth", Refusal.InvalidBirthDate), entry("Invalid photo URL", Refusal.InvalidPhotoUrl),
            entry("Match not found", Refusal.MatchNotFound), entry("Match already has an opponent", Refusal.MatchFull),
            entry("Cannot join your own match", Refusal.OwnMatch), entry("Match is awaiting opponent", Refusal.AwaitingOpponent),
            entry("Not a player of this match", Refusal.NotAPlayer), entry("Not your turn", Refusal.NotYourTurn),
            entry("Illegal move", Refusal.IllegalMove),
            entry("No piece at", Refusal.IllegalMove), entry("Invalid promotion", Refusal.IllegalMove), entry("Game is over", Refusal.GameOver));

    public static RuntimeException of(int status, ErrorJson error) {
        String message = Optional.ofNullable(error.error()).orElse("");
        return BY_ERROR.stream().filter(entry -> message.startsWith(entry.getKey())).findFirst()
                .<RuntimeException>map(entry -> new RefusedException(entry.getValue(), message))
                .orElseGet(() -> status == 404 ? new RefusedException(Refusal.NotFound, message) : new BackendException("Rejected: " + message, null));
    }
}
