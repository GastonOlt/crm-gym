package com.crm.gym.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class GymMetrics {

    static final String REGISTRATIONS = "gym.registrations";
    static final String AUTHENTICATION_ATTEMPTS = "gym.authentication.attempts";
    static final String TRAININGS_CREATED = "gym.trainings";

    private final Counter traineeRegistrations;
    private final Counter trainerRegistrations;
    private final Counter successfulAuthentications;
    private final Counter failedAuthentications;
    private final Counter trainingsCreated;

    public GymMetrics(MeterRegistry registry) {
        traineeRegistrations = registrations(registry, "trainee");
        trainerRegistrations = registrations(registry, "trainer");
        successfulAuthentications = authenticationAttempts(registry, "success");
        failedAuthentications = authenticationAttempts(registry, "failure");
        trainingsCreated = Counter.builder(TRAININGS_CREATED)
                .description("Number of trainings created")
                .register(registry);
    }

    public void traineeRegistered() {
        traineeRegistrations.increment();
    }

    public void trainerRegistered() {
        trainerRegistrations.increment();
    }

    public void authenticationSucceeded() {
        successfulAuthentications.increment();
    }

    public void authenticationFailed() {
        failedAuthentications.increment();
    }

    public void trainingCreated() {
        trainingsCreated.increment();
    }

    private static Counter registrations(MeterRegistry registry, String role) {
        return Counter.builder(REGISTRATIONS)
                .description("Number of registered trainee and trainer profiles")
                .tag("role", role)
                .register(registry);
    }

    private static Counter authenticationAttempts(MeterRegistry registry, String result) {
        return Counter.builder(AUTHENTICATION_ATTEMPTS)
                .description("Number of authentication attempts by result")
                .tag("result", result)
                .register(registry);
    }
}
