package pl.vistula.bookshop;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Without PARTNER_API_URL the page shows a clear message instead of failing. */
class NotConfiguredPartnerTest extends IntegrationTestBase {

    @Test
    void reportsMissingConfiguration() {
        String body = get("/api/external-products").getBody();
        assertThat(JsonPath.<Boolean>read(body, "$.available")).isFalse();
        assertThat(JsonPath.<String>read(body, "$.message")).contains("not configured");
    }
}
