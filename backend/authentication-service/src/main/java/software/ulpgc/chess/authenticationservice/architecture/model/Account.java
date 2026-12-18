package software.ulpgc.chess.authenticationservice.architecture.model;

public record Account(String nickname, String email, String passwordHash, boolean closed) {
    private static final String NICKNAME_PATTERN = "(?!(?i:current)$)(?!\\d+$)[A-Za-z0-9][A-Za-z0-9_-]{1,23}[A-Za-z0-9]";
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private static final int MAX_EMAIL_LENGTH = 254;

    public Account {
        if (!nickname.matches(NICKNAME_PATTERN)) throw new IllegalArgumentException("Invalid nickname: " + nickname);
        if (email.length() > MAX_EMAIL_LENGTH || !email.matches(EMAIL_PATTERN)) throw new IllegalArgumentException("Invalid email: " + email);
    }

    public static Account of(String nickname, String email, String passwordHash) {
        return new Account(nickname, email, passwordHash, false);
    }

    public Account withPasswordHash(String passwordHash) {
        return new Account(nickname, email, passwordHash, closed);
    }

    public Account withEmail(String email) {
        return new Account(nickname, email, passwordHash, closed);
    }

    public Account close() {
        return new Account(nickname, email, passwordHash, true);
    }

    @Override
    public String toString() {
        return "Account[nickname=" + nickname + ", email=" + email + ", passwordHash=****, closed=" + closed + "]";
    }
}
