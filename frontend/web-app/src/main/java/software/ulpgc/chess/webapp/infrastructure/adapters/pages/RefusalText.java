package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.ports.Refusal;

import java.util.Map;

import static java.util.Map.entry;

public class RefusalText {
    private static final Map<Refusal, String> TEXTS = Map.ofEntries(
            entry(Refusal.InvalidCredentials, "El nickname, el correo o la contraseña no son correctos."),
            entry(Refusal.IncorrectPassword, "La contraseña no es correcta."),
            entry(Refusal.AccountExists, "Ese nickname ya está cogido."),
            entry(Refusal.EmailInUse, "Ese correo ya tiene una cuenta."),
            entry(Refusal.InvalidNickname, "Usa de 3 a 25 letras, números, guion o guion bajo."),
            entry(Refusal.InvalidEmail, "Ese correo no es válido."),
            entry(Refusal.InvalidPassword, "Tiene que tener entre 15 y 64 caracteres."),
            entry(Refusal.PasswordIsNickname, "No puede ser tu nickname."),
            entry(Refusal.MissingName, "Escribe tu nombre."),
            entry(Refusal.InvalidBirthDate, "Esa fecha no es válida."),
            entry(Refusal.InvalidPhotoUrl, "Tiene que ser un enlace que empiece por http:// o https://."),
            entry(Refusal.MatchFull, "Alguien se ha unido antes que tú."),
            entry(Refusal.OwnMatch, "Es tu propia sala."),
            entry(Refusal.NotYourTurn, "No es tu turno."),
            entry(Refusal.IllegalMove, "Esa jugada no es legal."),
            entry(Refusal.GameOver, "La partida ya ha terminado."),
            entry(Refusal.AwaitingOpponent, "Todavía no tienes rival."),
            entry(Refusal.NotAPlayer, "No juegas en esta partida."),
            entry(Refusal.InvalidSession, "Tu sesión ha caducado. Vuelve a entrar."),
            entry(Refusal.MatchNotFound, "Esa partida ya no está."),
            entry(Refusal.NotFound, "Eso ya no está."));

    public static String of(Refusal refusal) {
        return TEXTS.getOrDefault(refusal, "No se ha podido completar.");
    }
}
