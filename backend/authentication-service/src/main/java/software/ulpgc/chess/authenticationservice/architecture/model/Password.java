package software.ulpgc.chess.authenticationservice.architecture.model;

public record Password(String value) {
    private static final int MIN_LENGTH = 15;
    private static final int MAX_LENGTH = 64;

    public Password {
        long length = value.codePoints().count();
        if (length < MIN_LENGTH || length > MAX_LENGTH) throw new IllegalArgumentException("Password must be 15 to 64 characters");
    }

    public void requireDifferentFrom(String nickname) {
        if (value.equalsIgnoreCase(nickname)) throw new IllegalArgumentException("Password must not be the nickname");
    }

    @Override
    public String toString() {
        return "Password[****]";
    }
}
