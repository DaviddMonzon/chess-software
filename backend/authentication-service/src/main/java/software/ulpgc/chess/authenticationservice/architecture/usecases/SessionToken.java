package software.ulpgc.chess.authenticationservice.architecture.usecases;

import java.security.SecureRandom;
import java.util.Base64;

public class SessionToken {
    private static final int BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String random() {
        byte[] bytes = new byte[BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
