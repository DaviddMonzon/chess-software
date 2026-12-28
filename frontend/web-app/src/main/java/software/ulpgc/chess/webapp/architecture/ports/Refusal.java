package software.ulpgc.chess.webapp.architecture.ports;

public enum Refusal {
    InvalidCredentials, InvalidSession, IncorrectPassword, AccountExists, EmailInUse, InvalidNickname, InvalidEmail, InvalidPassword, PasswordIsNickname,
    MissingName, InvalidBirthDate, InvalidPhotoUrl, MatchNotFound, MatchFull, OwnMatch, AwaitingOpponent, NotAPlayer, NotYourTurn, IllegalMove, GameOver,
    NotFound
}
