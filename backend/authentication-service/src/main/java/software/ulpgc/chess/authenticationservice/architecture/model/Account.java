package software.ulpgc.chess.authenticationservice.architecture.model;

public record Account(String nickname, String email, String passwordHash) {
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private static final int MAX_EMAIL_LENGTH = 254;

    public Account {
        if (email.length() > MAX_EMAIL_LENGTH || !email.matches(EMAIL_PATTERN)) throw new IllegalArgumentException("Invalid email: " + email);
    }
}
