package software.ulpgc.chess.matchservice.infrastructure;

import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;
import java.util.Map;
import java.util.Optional;

public class Settings {
    private final Map<String, String> environment;

    public Settings(Map<String, String> environment) {
        this.environment = Map.copyOf(environment);
    }

    public int port() {
        return Integer.parseInt(optional("PORT", "8081"));
    }

    public String serviceKey() {
        return required("SERVICE_KEY");
    }

    public String gameServiceUrl() {
        return optional("GAME_SERVICE_URL", "http://localhost:8080");
    }

    public String authenticationServiceUrl() {
        return optional("AUTHENTICATION_SERVICE_URL", "http://localhost:8083");
    }

    public String playerServiceUrl() {
        return optional("PLAYER_SERVICE_URL", "http://localhost:8084");
    }

    public DataSource database() {
        PGSimpleDataSource database = new PGSimpleDataSource();
        database.setURL(optional("DATABASE_URL", "jdbc:postgresql://localhost:5432/matches"));
        database.setUser(optional("DATABASE_USER", "matches"));
        database.setPassword(required("DATABASE_PASSWORD"));
        return database;
    }

    private String optional(String name, String defaultValue) {
        return environment.getOrDefault(name, defaultValue);
    }

    private String required(String name) {
        return Optional.ofNullable(environment.get(name))
                .filter(value -> !value.isBlank())
                .orElseThrow(() -> new IllegalStateException(name + " is not set"));
    }
}
