package dev.shopkube.lab;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Simulates cache warming. Readiness stays off until every runner has finished. */
@Component
class SlowStart implements ApplicationRunner {

    private final Duration warmup;

    SlowStart(@Value("${lab.warmup:0s}") Duration warmup) {
        this.warmup = warmup;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Thread.sleep(warmup);
    }
}
