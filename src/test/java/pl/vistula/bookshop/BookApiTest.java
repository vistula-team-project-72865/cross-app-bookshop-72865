package pl.vistula.bookshop;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookApiTest extends IntegrationTestBase {

    @Test
    void listsSeededBooksSortedByTitle() {
        ResponseEntity<String> res = get("/api/books");
        assertThat(res.getStatusCode().value()).isEqualTo(200);
        List<String> titles = JsonPath.read(res.getBody(), "$[*].title");
        assertThat(titles).hasSizeGreaterThanOrEqualTo(8).contains("Solaris", "Clean Code");
        assertThat(titles).isSorted();
    }

    @Test
    void searchesByTitleOrAuthorIgnoringCase() {
        List<String> titles = JsonPath.read(get("/api/books?q=lEm").getBody(), "$[*].title");
        assertThat(titles).containsExactly("Solaris");
    }

    @Test
    void fullCrudLifecycle() {
        // CREATE -> 201 + Location
        ResponseEntity<String> created = send("POST", "/api/books", """
                {"title":"Pan Tadeusz","author":"Adam Mickiewicz","description":"Epic poem","price":25.00,"stock":3}
                """);
        assertThat(created.getStatusCode().value()).isEqualTo(201);
        Integer id = JsonPath.read(created.getBody(), "$.id");
        assertThat(created.getHeaders().getLocation()).hasToString("/api/books/" + id);

        // READ
        assertThat(JsonPath.<String>read(get("/api/books/" + id).getBody(), "$.author")).isEqualTo("Adam Mickiewicz");

        // UPDATE
        ResponseEntity<String> updated = send("PUT", "/api/books/" + id, """
                {"title":"Pan Tadeusz","author":"Adam Mickiewicz","description":"Epic poem","price":19.99,"stock":10}
                """);
        assertThat(updated.getStatusCode().value()).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(updated.getBody(), "$.stock")).isEqualTo(10);

        // DELETE -> 204, then 404
        assertThat(send("DELETE", "/api/books/" + id, null).getStatusCode().value()).isEqualTo(204);
        assertThat(get("/api/books/" + id).getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void rejectsInvalidBookWith400AndFieldErrors() {
        ResponseEntity<String> res = send("POST", "/api/books", """
                {"title":"","author":"X","price":-1,"stock":null}
                """);
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(JsonPath.<String>read(res.getBody(), "$.errors.title")).isNotBlank();
        assertThat(JsonPath.<String>read(res.getBody(), "$.errors.price")).isNotBlank();
        assertThat(JsonPath.<String>read(res.getBody(), "$.errors.stock")).isNotBlank();
    }

    @Test
    void unknownBookGives404ProblemDetail() {
        ResponseEntity<String> res = get("/api/books/999999");
        assertThat(res.getStatusCode().value()).isEqualTo(404);
        assertThat(JsonPath.<String>read(res.getBody(), "$.detail")).contains("999999");
    }
}
