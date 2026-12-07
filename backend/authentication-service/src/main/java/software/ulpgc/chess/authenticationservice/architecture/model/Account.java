package software.ulpgc.chess.authenticationservice.architecture.model;

public record Account(String nickname, String email, String passwordHash) {
    private static final String NICKNAME_PATTERN = "(?!\\d+$)[A-Za-z0-9][A-Za-z0-9_-]{1,23}[A-Za-z0-9]";
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private static final int MAX_EMAIL_LENGTH = 254;

    public Account {
        if (!nickname.matches(NICKNAME_PATTERN)) throw new IllegalArgumentException("Invalid nickname: " + nickname);
        if (email.length() > MAX_EMAIL_LENGTH || !email.matches(EMAIL_PATTERN)) throw new IllegalArgumentException("Invalid email: " + email);
    }

    @Override
    public String toString() {
        return "Account[nickname=" + nickname + ", email=" + email + ", passwordHash=****]";
    }
}
