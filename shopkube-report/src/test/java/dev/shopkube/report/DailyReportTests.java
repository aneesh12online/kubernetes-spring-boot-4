package dev.shopkube.report;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(DailyReport.class)
@Testcontainers
@Sql(statements = {
        "create table orders (total numeric(12, 2), created_at timestamptz)",
        "insert into orders values (10, '2026-12-01T00:00:00Z'), (5.50, '2026-12-01T23:59:59Z'), "
                + "(99, '2026-12-02T00:00:00Z')" })
class DailyReportTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    DailyReport report;

    @Autowired
    JdbcClient jdbc;

    @Test
    void runningTwiceGivesOneCorrectRow() {
        var day = LocalDate.of(2026, 12, 1);

        report.generate(day);
        report.generate(day);

        var rows = jdbc.sql("select orders, revenue from daily_report "
                + "where day = '2026-12-01'").query(DailyReport.Row.class).list();
        assertThat(rows).singleElement().satisfies(row -> {
            assertThat(row.orders()).isEqualTo(2);
            assertThat(row.revenue()).isEqualByComparingTo("15.50");
        });
    }
}
