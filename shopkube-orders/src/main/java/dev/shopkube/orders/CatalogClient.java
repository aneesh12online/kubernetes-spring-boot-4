package dev.shopkube.orders;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class CatalogClient {

    public record Product(String sku, String name, BigDecimal price) {
    }

    private final RestClient http;

    public CatalogClient(RestClient.Builder builder,
            @Value("${orders.catalog-url}") String catalogUrl) {
        this.http = builder.baseUrl(catalogUrl).build();
    }

    /** Two more attempts on connection problems and 5xx, never on 4xx. */
    @Retryable(includes = { ResourceAccessException.class, HttpServerErrorException.class },
            maxRetries = 2, delay = 100, multiplier = 2, jitter = 50)
    @ConcurrencyLimit(50)
    public Product find(String sku) {
        try {
            return http.get().uri("/api/products/{sku}", sku).retrieve().body(Product.class);
        }
        catch (HttpClientErrorException.NotFound ex) {
            throw new UnknownProductException(sku);
        }
    }
}
