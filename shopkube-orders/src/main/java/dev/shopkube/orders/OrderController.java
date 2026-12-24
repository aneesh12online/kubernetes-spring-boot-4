package dev.shopkube.orders;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    public record NewOrder(@NotBlank String sku, @Min(1) int quantity) {
    }

    private final OrderRepository orders;
    private final CatalogClient catalog;

    public OrderController(OrderRepository orders, CatalogClient catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Order create(@Valid @RequestBody NewOrder request) {
        // Call the catalog before touching the database, so that no
        // connection is held while we wait for another service.
        var product = catalog.find(request.sku());
        var total = product.price().multiply(BigDecimal.valueOf(request.quantity()));
        var order = orders.save(new Order(request.sku(), request.quantity(), total));
        log.info("Order {} created for {}", order.getId(), order.getSku());
        return order;
    }

    @GetMapping
    List<Order> all() {
        return orders.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<Order> one(@PathVariable Long id) {
        return ResponseEntity.of(orders.findById(id));
    }
}
