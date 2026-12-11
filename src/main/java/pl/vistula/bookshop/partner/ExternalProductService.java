package pl.vistula.bookshop.partner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.vistula.bookshop.product.ProductDto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Fetches the partner's products and keeps the last good result in memory.
 * If the partner is down, our own shop keeps working: we return a clear message
 * (and the last known products marked as "stale") instead of an error.
 */
@Service
public class ExternalProductService {

    private static final Logger log = LoggerFactory.getLogger(ExternalProductService.class);

    private record Snapshot(List<ProductDto> products, OffsetDateTime fetchedAt) { }

    private final PartnerClient client;
    private final PartnerProperties properties;
    private final AtomicReference<Snapshot> lastGood = new AtomicReference<>();

    public ExternalProductService(PartnerClient client, PartnerProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    public ExternalProductsResponse getExternalProducts() {
        if (!client.isConfigured()) {
            return new ExternalProductsResponse(false, false, properties.name(), null, null,
                    "Partner API is not configured yet (set PARTNER_API_URL).", List.of());
        }
        try {
            List<ProductDto> products = client.fetchProducts();
            Snapshot snapshot = new Snapshot(products, OffsetDateTime.now());
            lastGood.set(snapshot);
            return new ExternalProductsResponse(true, false, properties.name(), client.productsUrl(),
                    snapshot.fetchedAt(), null, products);
        } catch (RuntimeException e) {
            log.warn("Partner API {} unavailable: {}", client.productsUrl(), e.toString());
            Snapshot cached = lastGood.get();
            String message = "Partner API is temporarily unavailable ("
                    + e.getClass().getSimpleName() + ").";
            if (cached != null) {
                return new ExternalProductsResponse(false, true, properties.name(), client.productsUrl(),
                        cached.fetchedAt(), message + " Showing the last known products.", cached.products());
            }
            return new ExternalProductsResponse(false, false, properties.name(), client.productsUrl(),
                    null, message, List.of());
        }
    }
}
