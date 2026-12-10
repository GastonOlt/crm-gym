package com.crm.gym.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class MemoryHealthIndicator implements HealthIndicator {

    static final double MAX_USAGE_RATIO = 0.9;

    private static final Logger log = LoggerFactory.getLogger(MemoryHealthIndicator.class);
    private static final long BYTES_PER_MB = 1024 * 1024;

    @Override
    public Health health() {
        Runtime runtime = Runtime.getRuntime();
        return evaluate(runtime.totalMemory() - runtime.freeMemory(), runtime.maxMemory());
    }

    Health evaluate(long usedBytes, long maxBytes) {
        double usageRatio = (double) usedBytes / maxBytes;
        Health.Builder builder;
        if (usageRatio < MAX_USAGE_RATIO) {
            builder = Health.up();
        } else {
            log.warn("Memory health check failed: heap usage {}% exceeds the {}% limit",
                    Math.round(usageRatio * 100), Math.round(MAX_USAGE_RATIO * 100));
            builder = Health.down();
        }
        return builder
                .withDetail("usedPercent", Math.round(usageRatio * 100))
                .withDetail("usedMb", usedBytes / BYTES_PER_MB)
                .withDetail("maxMb", maxBytes / BYTES_PER_MB)
                .build();
    }
}
