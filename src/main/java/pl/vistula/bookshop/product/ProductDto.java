package pl.vistula.bookshop.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * The SHARED JSON format agreed with the partner application (see docs/API-CONTRACT.md).
 * Both applications return a JSON array of these objects from GET /api/products.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(Long id, String name, String description, BigDecimal price,
                         String currency, Integer stock, String category, String supplier) {
}
