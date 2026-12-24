package dev.shopkube.lab;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProbeStateTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void refusingTrafficTurnsReadinessOffButNotLiveness() {
        assertThat(mvc.post().uri("/api/state/refuse")).hasStatusOk();

        assertThat(mvc.get().uri("/actuator/health/readiness")).hasStatus(503)
                .bodyJson().extractingPath("$.status").isEqualTo("OUT_OF_SERVICE");
        assertThat(mvc.get().uri("/actuator/health/liveness")).hasStatusOk();

        assertThat(mvc.post().uri("/api/state/accept")).hasStatusOk();
        assertThat(mvc.get().uri("/actuator/health/readiness")).hasStatusOk();
    }

    @Test
    void brokenTurnsLivenessOff() {
        assertThat(mvc.post().uri("/api/state/broken")).hasStatusOk();

        assertThat(mvc.get().uri("/actuator/health/liveness")).hasStatus(503)
                .bodyJson().extractingPath("$.status").isEqualTo("DOWN");
    }
}
