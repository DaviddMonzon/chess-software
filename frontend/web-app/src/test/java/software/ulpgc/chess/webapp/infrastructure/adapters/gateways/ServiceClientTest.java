package software.ulpgc.chess.webapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.webapp.architecture.ports.BackendException;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.ports.UnreachableBackendException;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceClientTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/things/known", context -> context.result("{\"name\":\"a\"}"));
        config.routes.get("/things/unknown", context -> context.status(404).result("{\"error\":\"Thing not found: unknown\"}"));
        config.routes.get("/broken", context -> context.status(500).result("Boom"));
        config.routes.get("/unavailable", context -> context.status(503).result("{\"error\":\"Game service is unavailable\"}"));
        config.routes.get("/slow", context -> Thread.sleep(2000));
        config.routes.get("/private", context -> context.result(context.header("Authorization")));
        config.routes.post("/things", context -> context.status(201).result(context.body()));
        config.routes.post("/rejected", context -> context.status(409).result("{\"error\":\"Not your turn\"}"));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5));

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void findsAKnownResourceAndMissesAnUnknownOne() {
        assertEquals(Optional.of("{\"name\":\"a\"}"), client.find("/things/known"));
        assertEquals(Optional.empty(), client.find("/things/unknown"));
    }

    @Test
    void sendsTheTokenAsBearer() {
        assertEquals("Bearer abc", client.get("/private", "abc"));
    }

    @Test
    void sendsTheBodyAsJson() {
        assertEquals("{\"name\":\"a\"}", client.post("/things", Map.of("name", "a")));
    }

    @Test
    void knownRejectionBecomesARefusal() {
        assertEquals(Refusal.NotYourTurn, assertThrows(RefusedException.class, () -> client.post("/rejected", Map.of(), "abc")).refusal());
    }

    @Test
    void serverErrorIsABackendFailure() {
        assertThrows(BackendException.class, () -> client.get("/broken", "abc"));
    }

    @Test
    void stoppedServiceIsUnreachable() {
        service.stop();
        assertThrows(UnreachableBackendException.class, () -> client.find("/things/known"));
    }

    @Test
    void unavailableServiceBehindIsUnreachable() {
        assertThrows(UnreachableBackendException.class, () -> client.get("/unavailable", "abc"));
    }

    @Test
    void serviceThatTakesTooLongIsUnreachable() {
        ServiceClient impatient = new ServiceClient("http://localhost:" + service.port(), Duration.ofMillis(200));
        assertThrows(UnreachableBackendException.class, () -> impatient.get("/slow", "abc"));
    }
}
