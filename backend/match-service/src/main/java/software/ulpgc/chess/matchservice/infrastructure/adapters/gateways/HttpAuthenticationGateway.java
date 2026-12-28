package software.ulpgc.chess.matchservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.chess.matchservice.architecture.ports.AuthenticationGateway;
import software.ulpgc.chess.matchservice.architecture.usecases.InvalidSessionException;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HttpAuthenticationGateway implements AuthenticationGateway {
    private final HttpServiceClient client;

    public HttpAuthenticationGateway(String url) {
        this.client = new HttpServiceClient("Authentication", url);
    }

    @Override
    public String nicknameOf(String token) {
        return new Gson().fromJson(checked(client.send(sessionRequest(token))), JsonObject.class).get("nickname").getAsString();
    }

    private HttpRequest sessionRequest(String token) {
        return client.request("/v1/sessions/current")
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
    }

    private String checked(HttpResponse<String> response) {
        if (response.statusCode() == 401) throw new InvalidSessionException();
        if (response.statusCode() >= 300) throw client.unavailable(response.statusCode());
        return response.body();
    }
}
