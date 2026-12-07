package software.ulpgc.chess.authenticationservice.infrastructure.adapters.hashing;

import software.ulpgc.chess.authenticationservice.architecture.model.Password;
import software.ulpgc.chess.authenticationservice.architecture.ports.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String SCHEME = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final String HASH_PATTERN = "pbkdf2-sha256\\$\\d+\\$[A-Za-z0-9_-]+\\$[A-Za-z0-9_-]+";
    private static final String DECOY_HASH = SCHEME + "$" + ITERATIONS + "$" + "A".repeat(22) + "$" + "A".repeat(43);
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public String hash(Password password) {
        byte[] salt = newSalt();
        return String.join("$", SCHEME, String.valueOf(ITERATIONS), encode(salt), encode(derive(password.value(), salt, ITERATIONS)));
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        boolean wellFormed = passwordHash.matches(HASH_PATTERN);
        String[] parts = (wellFormed ? passwordHash : DECOY_HASH).split("\\$");
        byte[] derived = derive(password, decode(parts[2]), Integer.parseInt(parts[1]));
        return wellFormed && MessageDigest.isEqual(derived, decode(parts[3]));
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Could not hash the password", e);
        }
    }

    private static byte[] newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return salt;
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] decode(String text) {
        return Base64.getUrlDecoder().decode(text);
    }
}
