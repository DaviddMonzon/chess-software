package software.ulpgc.chess.webapp.infrastructure;

import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.webapp.architecture.ports.Refusal;
import software.ulpgc.chess.webapp.architecture.ports.RefusedException;
import software.ulpgc.chess.webapp.architecture.ports.UnreachableBackendException;
import software.ulpgc.chess.webapp.infrastructure.adapters.endpoints.Site;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.RefusalText;

import java.util.Set;

import static java.lang.System.Logger.Level.ERROR;
import static java.lang.System.Logger.Level.WARNING;

public class ErrorPages {
    private static final System.Logger LOGGER = System.getLogger(ErrorPages.class.getName());
    private static final Set<Refusal> MISSING = Set.of(Refusal.NOT_FOUND, Refusal.MATCH_NOT_FOUND);

    public static void registerIn(JavalinConfig config, Site site) {
        config.routes.exception(Exception.class, (exception, context) -> failure(site, context, exception));
        config.routes.exception(NotFoundResponse.class, (_, context) -> missing(site, context));
        config.routes.exception(RefusedException.class, (exception, context) -> refused(site, context, exception));
        config.routes.exception(UnreachableBackendException.class, (exception, context) -> {
            LOGGER.log(WARNING, exception.getMessage());
            site.showFailure(context, 503, "Sin conexión", "Ahora mismo no llegamos al servidor de partidas. Prueba otra vez en unos segundos.");
        });
        config.routes.error(404, "html", context -> missing(site, context));
    }

    private static void refused(Site site, Context context, RefusedException exception) {
        if (exception.refusal() == Refusal.INVALID_SESSION) context.redirect("/login", HttpStatus.SEE_OTHER);
        else if (MISSING.contains(exception.refusal())) missing(site, context);
        else site.showFailure(context, 409, "No se ha podido", RefusalText.of(exception.refusal()));
    }

    private static void missing(Site site, Context context) {
        site.showFailure(context, 404, "No está aquí", "Esta página no existe o la partida ya no está.");
    }

    private static void failure(Site site, Context context, Exception exception) {
        LOGGER.log(ERROR, "Request failed", exception);
        site.showFailure(context, 500, "Algo ha fallado", "No se ha podido completar. Inténtalo de nuevo en unos segundos.");
    }
}
