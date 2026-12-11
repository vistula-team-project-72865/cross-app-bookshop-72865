package pl.vistula.bookshop.partner;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Used by OUR web page. Always answers 200 with a status object, so the page can show
 * "partner unavailable" without breaking the rest of the shop.
 */
@RestController
public class ExternalProductController {

    private final ExternalProductService service;

    public ExternalProductController(ExternalProductService service) {
        this.service = service;
    }

    @GetMapping("/api/external-products")
    public ExternalProductsResponse externalProducts() {
        return service.getExternalProducts();
    }
}
