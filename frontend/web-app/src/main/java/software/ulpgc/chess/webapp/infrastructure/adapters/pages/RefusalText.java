package software.ulpgc.chess.webapp.infrastructure.adapters.pages;

import software.ulpgc.chess.webapp.architecture.ports.Refusal;

import java.util.Map;

import static java.util.Map.entry;

public class RefusalText {
    private static final Map<Refusal, String> TEXTS = Map.ofEntries(
            entry(Refusal.INVALID_CREDENTIALS, "El nickname, el correo o la contraseña no son correctos."),
            entry(Refusal.INCORRECT_PASSWORD, "La contraseña no es correcta."),
            entry(Refusal.ACCOUNT_EXISTS, "Ese nickname ya está cogido."),
            entry(Refusal.EMAIL_IN_USE, "Ese correo ya tiene una cuenta."),
            entry(Refusal.INVALID_NICKNAME, "Usa de 3 a 25 letras, números, guion o guion bajo."),
            entry(Refusal.INVALID_EMAIL, "Ese correo no es válido."),
            entry(Refusal.INVALID_PASSWORD, "Tiene que tener entre 15 y 64 caracteres."),
            entry(Refusal.PASSWORD_IS_NICKNAME, "No puede ser tu nickname."),
            entry(Refusal.MISSING_NAME, "Escribe tu nombre."),
            entry(Refusal.INVALID_BIRTH_DATE, "Esa fecha no es válida."),
            entry(Refusal.INVALID_PHOTO_URL, "Tiene que ser un enlace que empiece por http:// o https://."),
            entry(Refusal.MATCH_FULL, "Alguien se ha unido antes que tú."),
            entry(Refusal.OWN_MATCH, "Es tu propia sala."),
            entry(Refusal.NOT_YOUR_TURN, "No es tu turno."),
            entry(Refusal.ILLEGAL_MOVE, "Esa jugada no es legal."),
            entry(Refusal.GAME_OVER, "La partida ya ha terminado."),
            entry(Refusal.AWAITING_OPPONENT, "Todavía no tienes rival."),
            entry(Refusal.NOT_A_PLAYER, "No juegas en esta partida."),
            entry(Refusal.INVALID_SESSION, "Tu sesión ha caducado. Vuelve a entrar."),
            entry(Refusal.MATCH_NOT_FOUND, "Esa partida ya no está."),
            entry(Refusal.NOT_FOUND, "Eso ya no está."));

    public static String of(Refusal refusal) {
        return TEXTS.getOrDefault(refusal, "No se ha podido completar.");
    }
}
