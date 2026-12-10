package com.crm.gym.health;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MemoryHealthIndicatorTest {

    private static final long MB = 1024 * 1024;

    private final MemoryHealthIndicator indicator = new MemoryHealthIndicator();

    @Test
    void evaluateShouldBeUpWithUsageDetailsWhenUsageIsBelowLimit() {
        Health health = indicator.evaluate(512 * MB, 1024 * MB);

        assertEquals(Status.UP, health.getStatus());
        assertEquals(50L, health.getDetails().get("usedPercent"));
        assertEquals(512L, health.getDetails().get("usedMb"));
        assertEquals(1024L, health.getDetails().get("maxMb"));
    }

    @Test
    void evaluateShouldBeDownWhenUsageReachesLimit() {
        Health health = indicator.evaluate(950 * MB, 1000 * MB);

        assertEquals(Status.DOWN, health.getStatus());
        assertEquals(95L, health.getDetails().get("usedPercent"));
    }

    @Test
    void healthShouldReportCurrentHeapUsage() {
        Health health = indicator.health();

        assertNotNull(health.getStatus());
        assertNotNull(health.getDetails().get("maxMb"));
    }
}
