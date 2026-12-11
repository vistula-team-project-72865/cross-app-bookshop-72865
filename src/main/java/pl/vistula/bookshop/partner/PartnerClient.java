package pl.vistula.bookshop.partner;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pl.vistula.bookshop.product.ProductDto;

import java.net.http.HttpClient;
import java.util.List;

/** Calls the partner application's REST API (backend-to-backend, never its database). */
@Component
public class PartnerClient {

    private static final ParameterizedTypeReference<List<ProductDto>> PRODUCT_LIST =
            new ParameterizedTypeReference<>() { };

    private final PartnerProperties properties;
    private final RestClient restClient;

    public PartnerClient(PartnerProperties properties) {
        this.properties = properties;
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(properties.readTimeout());
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return properties.baseUrl() != null && !properties.baseUrl().isBlank();
    }

    public String productsUrl() {
        return isConfigured() ? properties.baseUrl().replaceAll("/+$", "") + "/api/products" : null;
    }

    /** GET {partner}/api/products – throws an exception if the partner is unreachable or returns an error. */
    public List<ProductDto> fetchProducts() {
        List<ProductDto> products = restClient.get()
                .uri(productsUrl())
                .retrieve()
                .body(PRODUCT_LIST);
        return products == null ? List.of() : products;
    }
}
