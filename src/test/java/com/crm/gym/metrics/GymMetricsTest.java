package com.crm.gym.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GymMetricsTest {

    private MeterRegistry registry;
    private GymMetrics metrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        metrics = new GymMetrics(registry);
    }

    @Test
    void registrationsShouldBeCountedByRole() {
        metrics.traineeRegistered();
        metrics.traineeRegistered();
        metrics.trainerRegistered();

        assertEquals(2.0, count(GymMetrics.REGISTRATIONS, "role", "trainee"));
        assertEquals(1.0, count(GymMetrics.REGISTRATIONS, "role", "trainer"));
    }

    @Test
    void authenticationAttemptsShouldBeCountedByResult() {
        metrics.authenticationSucceeded();
        metrics.authenticationFailed();
        metrics.authenticationFailed();

        assertEquals(1.0, count(GymMetrics.AUTHENTICATION_ATTEMPTS, "result", "success"));
        assertEquals(2.0, count(GymMetrics.AUTHENTICATION_ATTEMPTS, "result", "failure"));
    }

    @Test
    void trainingsCreatedShouldBeCounted() {
        metrics.trainingCreated();

        assertEquals(1.0, registry.get(GymMetrics.TRAININGS_CREATED).counter().count());
    }

    private double count(String name, String tagKey, String tagValue) {
        return registry.get(name).tag(tagKey, tagValue).counter().count();
    }
}
