package software.ulpgc.chess.userservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.chess.userservice.architecture.ports.PlayerGateway;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class HttpPlayerGateway implements PlayerGateway {
    private static final int CONFLICT = 409;
    private static final String SERVICE_KEY_HEADER = "Service-Key";
    private final HttpServiceClient client;
    private final String serviceKey;

    public HttpPlayerGateway(String url, String serviceKey) {
        this.client = new HttpServiceClient("Player", url);
        this.serviceKey = serviceKey;
    }

    @Override
    public void create(String nickname, String skillLevel) {
        check(client.send(client.request("/v1/players")
                .header(SERVICE_KEY_HEADER, serviceKey)
                .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(Map.of("nickname", nickname, "skillLevel", skillLevel))))
                .build()));
    }

    private void check(HttpResponse<String> response) {
        if (response.statusCode() == 400) throw new IllegalArgumentException(errorOf(response.body()));
        if (response.statusCode() >= 300 && response.statusCode() != CONFLICT) throw client.unavailable(response.statusCode());
    }

    private static String errorOf(String json) {
        return new Gson().fromJson(json, JsonObject.class).get("error").getAsString();
    }
}
