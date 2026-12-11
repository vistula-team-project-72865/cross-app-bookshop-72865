package pl.vistula.bookshop.partner;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * partner.base-url     – public URL of the partner application (env PARTNER_API_URL)
 * partner.connect-timeout / partner.read-timeout – how long we wait before giving up
 */
@ConfigurationProperties(prefix = "partner")
public record PartnerProperties(String baseUrl, String name,
                                Duration connectTimeout, Duration readTimeout) {
}
