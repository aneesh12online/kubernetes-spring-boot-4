package dev.shopkube.catalog;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("catalog")
public record CatalogProperties(
        @DefaultValue("default") String source,
        String partnerApiKey,
        @DefaultValue List<Product> products) {

    public record Product(String sku, String name, BigDecimal price) {
    }

    public boolean partnerConfigured() {
        return partnerApiKey != null && !partnerApiKey.isBlank();
    }
}
