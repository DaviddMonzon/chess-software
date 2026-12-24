package software.ulpgc.chess.webapp.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.staticfiles.Location;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.Site;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpAuthenticationGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpGameGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpLichessGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpMatchGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpPlayerGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.HttpUserGateway;
import software.ulpgc.chess.webapp.infrastructure.adapters.gateways.ServiceClient;

import java.time.Clock;

public class Main {
    static void main() {
        Settings settings = new Settings(System.getenv());
        Gateways gateways = new Gateways(new HttpAuthenticationGateway(clientOf(settings, "AUTHENTICATION", "http://localhost:8083")),
                new HttpUserGateway(clientOf(settings, "USER", "http://localhost:8082")), new HttpPlayerGateway(clientOf(settings, "PLAYER", "http://localhost:8084")),
                new HttpMatchGateway(clientOf(settings, "MATCH", "http://localhost:8081")), new HttpGameGateway(clientOf(settings, "GAME", "http://localhost:8080")),
                new HttpLichessGateway(settings.lichessUrl(), Settings.TIMEOUT));
        Javalin.create(config -> init(config, gateways, Clock.system(settings.zone()))).start(settings.port());
    }

    private static ServiceClient clientOf(Settings settings, String service, String fallback) {
        return new ServiceClient(settings.serviceUrl(service, fallback), Settings.TIMEOUT);
    }

    static void init(JavalinConfig config, Gateways gateways, Clock clock) {
        Site site = new Site(clock);
        config.staticFiles.add("/public", Location.CLASSPATH);
        Routes.registerIn(config, gateways, site);
        config.routes.get("/health", context -> context.result("OK"));
        ErrorPages.registerIn(config, site);
    }
}
