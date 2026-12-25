package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.ports.BackendException;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class RefusalsTest {
    private static Refusal refusalOf(int status, String error) {
        return assertInstanceOf(RefusedException.class, Refusals.of(status, new ErrorJson(error))).refusal();
    }

    @Test
    void errorsAreRecognisedByTheirBeginning() {
        assertEquals(Refusal.ACCOUNT_EXISTS, refusalOf(409, "Account already exists: david_ms"));
        assertEquals(Refusal.INVALID_PASSWORD, refusalOf(400, "Password must be 15 to 64 characters"));
        assertEquals(Refusal.PASSWORD_IS_NICKNAME, refusalOf(400, "Password must not be the nickname"));
        assertEquals(Refusal.INVALID_BIRTH_DATE, refusalOf(400, "Invalid birth date: 2030-01-01"));
    }

    @Test
    void errorsFromOtherServicesShareTheSameRefusal() {
        assertEquals(Refusal.ACCOUNT_EXISTS, refusalOf(409, "User already exists: david_ms"));
        assertEquals(Refusal.ILLEGAL_MOVE, refusalOf(400, "No piece at e4"));
        assertEquals(Refusal.ILLEGAL_MOVE, refusalOf(400, "Invalid promotion: WhiteKing"));
    }

    @Test
    void unknownNotFoundIsANotFoundRefusal() {
        assertEquals(Refusal.NOT_FOUND, refusalOf(404, "Game not found: g1"));
    }

    @Test
    void unknownRejectionIsABackendFailure() {
        assertInstanceOf(BackendException.class, Refusals.of(400, new ErrorJson("Missing credentials")));
        assertInstanceOf(BackendException.class, Refusals.of(400, new ErrorJson(null)));
    }
}
