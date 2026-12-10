package com.crm.gym.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthIndicator.class);
    private static final int VALIDATION_TIMEOUT_SECONDS = 2;

    private final DataSource dataSource;

    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
                String database = connection.getMetaData().getDatabaseProductName();
                log.debug("Database health check passed: database={}", database);
                return Health.up().withDetail("database", database).build();
            }
            log.warn("Database health check failed: the connection is not valid");
            return Health.down().withDetail("reason", "The connection is not valid").build();
        } catch (SQLException e) {
            log.error("Database health check failed: {}", e.getMessage());
            return Health.down().withDetail("reason", "Cannot open a database connection").build();
        }
    }
}
