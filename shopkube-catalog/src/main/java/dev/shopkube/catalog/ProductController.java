package dev.shopkube.catalog;

import java.util.List;
import java.util.Map;

import dev.shopkube.catalog.CatalogProperties.Product;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final CatalogProperties catalog;

    public ProductController(CatalogProperties catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/products")
    List<Product> all() {
        return catalog.products();
    }

    @GetMapping("/products/{sku}")
    ResponseEntity<Product> one(@PathVariable String sku) {
        return ResponseEntity.of(catalog.products().stream()
                .filter(p -> p.sku().equals(sku))
                .findFirst());
    }

    /** Says where the configuration came from, never the secret itself. */
    @GetMapping("/source")
    Map<String, Object> source() {
        return Map.of("source", catalog.source(),
                "products", catalog.products().size(),
                "partnerConfigured", catalog.partnerConfigured());
    }
}
