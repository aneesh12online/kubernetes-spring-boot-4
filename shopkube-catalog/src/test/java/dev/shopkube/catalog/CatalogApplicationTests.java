package dev.shopkube.catalog;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogApplicationTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void returnsAProductBySku() {
        assertThat(mvc.get().uri("/api/products/MUG-01")).hasStatusOk()
                .bodyJson().extractingPath("$.price").isEqualTo(12.50);
    }

    @Test
    void unknownSkuIsNotFound() {
        assertThat(mvc.get().uri("/api/products/NOPE")).hasStatus(404);
    }

    @Test
    void probeGroupsAreAvailableWithoutAnyConfiguration() {
        assertThat(mvc.get().uri("/actuator/health/liveness")).hasStatusOk();
        assertThat(mvc.get().uri("/actuator/health/readiness")).hasStatusOk();
    }
}
