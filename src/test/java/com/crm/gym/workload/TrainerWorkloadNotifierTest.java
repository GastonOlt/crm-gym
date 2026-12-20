package com.crm.gym.workload;

import com.crm.gym.workload.client.TrainerWorkloadClient;
import com.crm.gym.workload.client.TrainerWorkloadRequest;
import feign.FeignException;
import feign.Request;
import feign.Response;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigurationProperties;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadNotifierTest {

    private static final int MINIMUM_CALLS = 2;
    private static final TrainerWorkloadEvent EVENT = new TrainerWorkloadEvent("Maria.Lopez", "Maria", "Lopez", true,
            LocalDate.of(2026, 12, 15), 60, ActionType.ADD);
    private static final Request REQUEST = Request.create(Request.HttpMethod.POST,
            "http://trainer-workload-service/api/v1/trainer-workloads", Map.of(), null, StandardCharsets.UTF_8, null);

    @Mock
    private TrainerWorkloadClient workloadClient;

    private TrainerWorkloadNotifier notifier;

    @BeforeEach
    void setUp() {
        Resilience4JConfigurationProperties resilienceProperties = new Resilience4JConfigurationProperties();
        resilienceProperties.setDisableThreadPool(true);
        Resilience4JCircuitBreakerFactory factory = new Resilience4JCircuitBreakerFactory(
                CircuitBreakerRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults(), null, resilienceProperties);
        WorkloadProperties properties = new WorkloadProperties(null,
                new WorkloadProperties.CircuitBreaker(MINIMUM_CALLS, MINIMUM_CALLS, 50, Duration.ofMinutes(1), 1));
        new WorkloadClientConfig().workloadCircuitBreakerCustomizer(properties).customize(factory);
        notifier = new TrainerWorkloadNotifier(workloadClient, factory);
    }

    @Test
    void eventShouldBeSentWithTheContractOfTheWorkloadService() {
        notifier.onWorkloadChanged(EVENT);

        verify(workloadClient).updateWorkload(new TrainerWorkloadRequest("Maria.Lopez", "Maria", "Lopez", true,
                LocalDate.of(2026, 12, 15), 60, ActionType.ADD));
    }

    @Test
    void timeoutShouldBeHandledWithoutFailingTheCaller() {
        doThrow(new RetryableException(-1, "Read timed out", Request.HttpMethod.POST,
                new SocketTimeoutException("Read timed out"), (Long) null, REQUEST))
                .when(workloadClient).updateWorkload(any());

        assertDoesNotThrow(() -> notifier.onWorkloadChanged(EVENT));
    }

    @Test
    void errorResponseShouldBeHandledWithoutFailingTheCaller() {
        doThrow(FeignException.errorStatus("updateWorkload",
                Response.builder().status(503).reason("Service Unavailable").request(REQUEST).build()))
                .when(workloadClient).updateWorkload(any());

        assertDoesNotThrow(() -> notifier.onWorkloadChanged(EVENT));
    }

    @Test
    void unreachableServiceShouldBeHandledWithoutFailingTheCaller() {
        doThrow(new IllegalStateException("No instances available")).when(workloadClient).updateWorkload(any());

        assertDoesNotThrow(() -> notifier.onWorkloadChanged(EVENT));
    }

    @Test
    void circuitShouldOpenAfterRepeatedFailuresAndStopCallingTheService() {
        doThrow(new IllegalStateException("down")).when(workloadClient).updateWorkload(any());

        for (int call = 0; call < MINIMUM_CALLS + 3; call++) {
            notifier.onWorkloadChanged(EVENT);
        }

        verify(workloadClient, times(MINIMUM_CALLS)).updateWorkload(any());
    }

    @Test
    void timeoutShouldBeDetectedInTheWholeCauseChain() {
        assertTrue(TrainerWorkloadNotifier.isTimeout(new RuntimeException(new SocketTimeoutException())));
        assertTrue(TrainerWorkloadNotifier.isTimeout(new TimeoutException()));
        assertFalse(TrainerWorkloadNotifier.isTimeout(new RuntimeException(new ConnectException())));
    }
}
