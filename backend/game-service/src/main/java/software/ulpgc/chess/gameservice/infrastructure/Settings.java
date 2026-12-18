package software.ulpgc.chess.gameservice.infrastructure;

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
        return Integer.parseInt(optional("PORT", "8080"));
    }

    public String serviceKey() {
        return required("SERVICE_KEY");
    }

    public DataSource database() {
        PGSimpleDataSource database = new PGSimpleDataSource();
        database.setURL(optional("DATABASE_URL", "jdbc:postgresql://localhost:5432/games"));
        database.setUser(optional("DATABASE_USER", "games"));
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
