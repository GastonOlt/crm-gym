package com.crm.gym.workload;

import com.crm.gym.workload.messaging.TrainerWorkloadMessage;
import com.crm.gym.workload.messaging.TrainerWorkloadPublisher;
import com.crm.gym.workload.messaging.WorkloadMessagingConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigurationProperties;
import org.springframework.jms.UncategorizedJmsException;

import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadNotifierTest {

    private static final int MINIMUM_CALLS = 2;
    private static final TrainerWorkloadEvent EVENT = new TrainerWorkloadEvent("Maria.Lopez", "Maria", "Lopez", true,
            LocalDate.of(2026, 12, 15), 60, ActionType.ADD);

    @Mock
    private TrainerWorkloadPublisher publisher;

    private TrainerWorkloadNotifier notifier;

    @BeforeEach
    void setUp() {
        Resilience4JConfigurationProperties resilienceProperties = new Resilience4JConfigurationProperties();
        resilienceProperties.setDisableThreadPool(true);
        Resilience4JCircuitBreakerFactory factory = new Resilience4JCircuitBreakerFactory(
                CircuitBreakerRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults(), null, resilienceProperties);
        WorkloadProperties properties = new WorkloadProperties("workload.queue",
                new WorkloadProperties.CircuitBreaker(MINIMUM_CALLS, MINIMUM_CALLS, 50, Duration.ofMinutes(1), 1));
        new WorkloadMessagingConfig().workloadCircuitBreakerCustomizer(properties).customize(factory);
        notifier = new TrainerWorkloadNotifier(publisher, factory);
    }

    @Test
    void eventShouldBePublishedWithTheContractOfTheWorkloadService() {
        notifier.onWorkloadChanged(EVENT);

        verify(publisher).publish(new TrainerWorkloadMessage("Maria.Lopez", "Maria", "Lopez", true,
                LocalDate.of(2026, 12, 15), 60, ActionType.ADD));
    }

    @Test
    void unavailableBrokerShouldBeHandledWithoutFailingTheCaller() {
        doThrow(new UncategorizedJmsException("Connection refused")).when(publisher).publish(any());

        assertDoesNotThrow(() -> notifier.onWorkloadChanged(EVENT));
    }

    @Test
    void circuitShouldOpenAfterRepeatedFailuresAndStopCallingTheBroker() {
        doThrow(new UncategorizedJmsException("Connection refused")).when(publisher).publish(any());

        for (int call = 0; call < MINIMUM_CALLS + 3; call++) {
            notifier.onWorkloadChanged(EVENT);
        }

        verify(publisher, times(MINIMUM_CALLS)).publish(any());
    }
}
