package pl.vistula.bookshop.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.vistula.bookshop.partner.PartnerClient;
import pl.vistula.bookshop.partner.PartnerProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class InfoController {

    private final PartnerProperties partner;
    private final PartnerClient client;

    public InfoController(PartnerProperties partner, PartnerClient client) {
        this.partner = partner;
        this.client = client;
    }

    @GetMapping("/api/info")
    public Map<String, Object> info() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("application", "Bookshop 72865");
        info.put("studentId", "72865");
        info.put("partnerStudentId", "73586");
        info.put("partnerName", partner.name());
        info.put("partnerProductsUrl", client.productsUrl());
        return info;
    }
}
