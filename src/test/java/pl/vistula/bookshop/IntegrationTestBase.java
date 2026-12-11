package pl.vistula.bookshop;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Starts the whole application on a random port against a REAL PostgreSQL database
 * running in Docker (Testcontainers). Flyway creates the schema and the demo books.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTestBase {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    static {
        POSTGRES.start(); // one container shared by all test classes
    }

    @Value("${local.server.port}")
    int port;

    protected RestClient http() {
        return RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    protected ResponseEntity<String> get(String path) {
        return http().get().uri(path).retrieve()
                .onStatus(s -> true, (req, res) -> { })
                .toEntity(String.class);
    }

    protected ResponseEntity<String> send(String method, String path, String json) {
        return http().method(org.springframework.http.HttpMethod.valueOf(method)).uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json == null ? "" : json)
                .retrieve()
                .onStatus(s -> true, (req, res) -> { })
                .toEntity(String.class);
    }
}
