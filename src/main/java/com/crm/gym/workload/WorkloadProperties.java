package com.crm.gym.workload;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("gym.workload")
public record WorkloadProperties(String queue, CircuitBreaker circuitBreaker) {

    public WorkloadProperties {
        if (queue == null || queue.isBlank()) {
            throw new IllegalStateException("gym.workload.queue is required");
        }
    }

    public record CircuitBreaker(int slidingWindowSize, int minimumNumberOfCalls, float failureRateThreshold,
                                 Duration waitDurationInOpenState, int permittedCallsInHalfOpenState) {
    }
}
