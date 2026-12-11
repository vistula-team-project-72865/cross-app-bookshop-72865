package pl.vistula.bookshop;

import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A tiny fake "partner application" (JDK HttpServer) stands in for the real partner,
 * so we can test both the happy path and the partner being DOWN.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ExternalProductsTest extends IntegrationTestBase {

    static final HttpServer PARTNER = startFakePartner();

    @DynamicPropertySource
    static void partnerUrl(DynamicPropertyRegistry registry) {
        registry.add("partner.base-url", () -> "http://localhost:" + PARTNER.getAddress().getPort());
        registry.add("partner.read-timeout", () -> "2s");
    }

    @Test
    @Order(1)
    void showsPartnerProductsWhenPartnerIsUp() {
        String body = get("/api/external-products").getBody();
        assertThat(JsonPath.<Boolean>read(body, "$.available")).isTrue();
        List<String> names = JsonPath.read(body, "$.products[*].name");
        assertThat(names).containsExactly("USB-C Cable", "Notebook A5");
        assertThat(JsonPath.<String>read(body, "$.products[0].supplier")).isEqualTo("Partner Shop 73586");
    }

    @Test
    @Order(2)
    void keepsWorkingWhenPartnerIsDown() {
        PARTNER.stop(0); // partner goes offline

        String body = get("/api/external-products").getBody();
        assertThat(JsonPath.<Boolean>read(body, "$.available")).isFalse();
        assertThat(JsonPath.<Boolean>read(body, "$.stale")).isTrue();          // last known data is kept
        assertThat(JsonPath.<String>read(body, "$.message")).contains("temporarily unavailable");
        assertThat(JsonPath.<List<String>>read(body, "$.products[*].name")).hasSize(2);

        // our own shop is not affected
        assertThat(get("/api/books").getStatusCode().value()).isEqualTo(200);
        assertThat(get("/api/products").getStatusCode().value()).isEqualTo(200);
    }

    @AfterAll
    static void stop() {
        PARTNER.stop(0);
    }

    private static HttpServer startFakePartner() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            byte[] json = """
                    [{"id":1,"name":"USB-C Cable","description":"1 m braided cable","price":19.99,
                      "currency":"PLN","stock":40,"category":"Electronics","supplier":"Partner Shop 73586",
                      "someExtraField":"ignored"},
                     {"id":2,"name":"Notebook A5","description":"Dotted, 120 pages","price":12.50,
                      "currency":"PLN","stock":0,"category":"Stationery","supplier":"Partner Shop 73586"}]
                    """.getBytes(StandardCharsets.UTF_8);
            server.createContext("/api/products", exchange -> {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.length);
                exchange.getResponseBody().write(json);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
