package software.ulpgc.chess.webapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import software.ulpgc.chess.webapp.architecture.model.Session;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.FailurePage;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Frame;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.SpanishText;
import software.ulpgc.chess.webapp.infrastructure.adapters.pages.Templates;

import java.time.Clock;
import java.util.Optional;

public class Site {
    private final Templates templates = new Templates();
    private final Clock clock;

    public Site(Clock clock) {
        this.clock = clock;
    }

    public Clock clock() {
        return clock;
    }

    public SpanishText text() {
        return new SpanishText(clock.getZone());
    }

    public void show(Context context, String template, String title, String tab, Object page) {
        String nickname = Optional.ofNullable(context.<Session>attribute(SignedInEndPoint.SESSION)).map(Session::nickname).orElse("");
        context.header("Cache-Control", "no-store").html(templates.render(template, page, new Frame(title, nickname, tab)));
    }

    public void showFailure(Context context, int status, String title, String message) {
        show(context.status(status), "failure", title, "", new FailurePage(title, message));
    }
}
