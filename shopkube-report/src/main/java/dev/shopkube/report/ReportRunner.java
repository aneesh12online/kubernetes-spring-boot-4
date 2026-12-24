package dev.shopkube.report;

import java.time.LocalDate;
import java.time.ZoneOffset;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Reads --day=2026-12-01 from the command line. The default is yesterday, in UTC. */
@Component
class ReportRunner implements ApplicationRunner {

    private final DailyReport report;

    ReportRunner(DailyReport report) {
        this.report = report;
    }

    @Override
    public void run(ApplicationArguments args) {
        var day = args.getOptionValues("day");
        report.generate(day == null ? LocalDate.now(ZoneOffset.UTC).minusDays(1)
                : LocalDate.parse(day.getFirst()));
    }
}
