package dev.shopkube.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Writes one summary row per day. Running it twice for a day is harmless. */
@Component
public class DailyReport {

    private static final Logger log = LoggerFactory.getLogger(DailyReport.class);

    private final JdbcClient jdbc;

    public DailyReport(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Row generate(LocalDate day) {
        jdbc.sql("""
                create table if not exists daily_report (
                    day date primary key, orders bigint not null, revenue numeric(14, 2) not null)
                """).update();
        jdbc.sql("""
                insert into daily_report (day, orders, revenue)
                select :day, count(*), coalesce(sum(total), 0) from orders
                where created_at >= :from and created_at < :to
                on conflict (day) do update
                    set orders = excluded.orders, revenue = excluded.revenue
                """)
                .param("day", day)
                .param("from", day.atStartOfDay().atOffset(ZoneOffset.UTC))
                .param("to", day.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC))
                .update();
        var row = jdbc.sql("select orders, revenue from daily_report where day = :day")
                .param("day", day).query(Row.class).single();
        log.info("Report for {}: {} orders, revenue {}", day, row.orders(), row.revenue());
        return row;
    }

    public record Row(long orders, BigDecimal revenue) {
    }
}
