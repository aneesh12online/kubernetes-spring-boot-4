package dev.shopkube.orders;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrdersIntegrationTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    static final AtomicInteger calls = new AtomicInteger();
    static final AtomicInteger failuresLeft = new AtomicInteger();
    static final HttpServer catalog = startCatalog();

    @Autowired
    MockMvcTester mvc;

    @DynamicPropertySource
    static void catalogUrl(DynamicPropertyRegistry registry) {
        registry.add("orders.catalog-url",
                () -> "http://localhost:" + catalog.getAddress().getPort());
    }

    @BeforeEach
    void reset() {
        calls.set(0);
        failuresLeft.set(0);
    }

    @AfterAll
    static void stopCatalog() {
        catalog.stop(0);
    }

    @Test
    void createsAnOrderWithThePriceFromTheCatalog() {
        assertThat(order("MUG-01", 2)).hasStatus(201)
                .bodyJson().extractingPath("$.total").isEqualTo(25.0);
    }

    @Test
    void retriesWhenTheCatalogFailsBriefly() {
        failuresLeft.set(2);
        assertThat(order("MUG-01", 1)).hasStatus(201);
        assertThat(calls).hasValue(3);
    }

    @Test
    void doesNotRetryAnUnknownProduct() {
        assertThat(order("NOPE", 1)).hasStatus(422);
        assertThat(calls).hasValue(1);
    }

    @Test
    void rejectsAZeroQuantity() {
        assertThat(order("MUG-01", 0)).hasStatus(400);
        assertThat(calls).hasValue(0);
    }

    private MvcTestResult order(String sku, int quantity) {
        return mvc.post().uri("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku": "%s", "quantity": %d}""".formatted(sku, quantity))
                .exchange();
    }

    private static HttpServer startCatalog() {
        try {
            var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/api/products/", exchange -> {
                calls.incrementAndGet();
                int status = 200;
                if (failuresLeft.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
                    status = 503;
                }
                else if (!exchange.getRequestURI().getPath().endsWith("MUG-01")) {
                    status = 404;
                }
                byte[] body = "{\"sku\":\"MUG-01\",\"name\":\"Spring mug\",\"price\":12.50}".getBytes();
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        }
        catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
