package pl.vistula.bookshop;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** The public API the partner calls must follow the shared contract (docs/API-CONTRACT.md). */
class ProductApiTest extends IntegrationTestBase {

    @Test
    void productsFollowTheSharedContractAndContainOnlyLocalData() {
        ResponseEntity<String> res = get("/api/products");
        assertThat(res.getStatusCode().value()).isEqualTo(200);

        List<Map<String, Object>> products = JsonPath.read(res.getBody(), "$");
        assertThat(products).isNotEmpty();
        assertThat(products).allSatisfy(p -> {
            assertThat(p).containsKeys("id", "name", "description", "price", "currency", "stock", "category", "supplier");
            assertThat(p.get("supplier")).isEqualTo("Bookshop 72865");
            assertThat(p.get("currency")).isEqualTo("PLN");
        });
    }

    @Test
    void singleProductAnd404() {
        Integer id = JsonPath.read(get("/api/products").getBody(), "$[0].id");
        assertThat(get("/api/products/" + id).getStatusCode().value()).isEqualTo(200);
        assertThat(get("/api/products/999999").getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void infoShowsStudentIds() {
        String body = get("/api/info").getBody();
        assertThat(JsonPath.<String>read(body, "$.studentId")).isEqualTo("72865");
        assertThat(JsonPath.<String>read(body, "$.partnerStudentId")).isEqualTo("73586");
    }
}
