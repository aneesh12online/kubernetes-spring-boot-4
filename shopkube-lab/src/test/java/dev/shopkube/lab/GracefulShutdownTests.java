package dev.shopkube.lab;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.Test;

import org.springframework.boot.SpringApplication;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

class GracefulShutdownTests {

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void aRunningRequestFinishesWhileTheContextCloses() throws Exception {
        var context = SpringApplication.run(LabApplication.class, "--server.port=0");
        var port = context.getBean(Environment.class).getProperty("local.server.port");
        var request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/work?ms=1500")).build();

        var response = http.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        Thread.sleep(500);
        long start = System.nanoTime();
        context.close();
        var waited = Duration.ofNanos(System.nanoTime() - start);

        assertThat(response.get().statusCode()).isEqualTo(200);
        assertThat(waited).isGreaterThan(Duration.ofMillis(500));
    }
}
