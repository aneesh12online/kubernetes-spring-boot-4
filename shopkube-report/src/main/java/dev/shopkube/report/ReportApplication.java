package dev.shopkube.report;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ReportApplication {

    public static void main(String[] args) {
        // Exit with the application's exit code, so that Kubernetes
        // can tell a failed run from a successful one.
        System.exit(SpringApplication.exit(SpringApplication.run(ReportApplication.class, args)));
    }
}
