package com.example.ledger.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Pins "today" to 2026-12-10 for tests that depend on the date. */
@TestConfiguration
public class FixedClockConfig {

    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-10T04:00:00Z"), ZoneId.of("Asia/Taipei"));

    @Bean
    @Primary
    Clock fixedClock() {
        return CLOCK;
    }
}
