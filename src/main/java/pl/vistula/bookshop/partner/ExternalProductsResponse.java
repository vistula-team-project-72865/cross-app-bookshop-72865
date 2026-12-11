package pl.vistula.bookshop.partner;

import pl.vistula.bookshop.product.ProductDto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * What our web page receives for the "External supplier products" section.
 *
 * available = true  -> products were just fetched from the partner API
 * available = false -> partner is down / not configured; products may contain the
 *                      last successfully fetched list (stale = true) or be empty
 */
public record ExternalProductsResponse(boolean available, boolean stale, String partner, String source,
                                       OffsetDateTime fetchedAt, String message,
                                       List<ProductDto> products) {
}
