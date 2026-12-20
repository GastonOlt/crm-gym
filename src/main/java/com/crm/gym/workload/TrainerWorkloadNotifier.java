package com.crm.gym.workload;

import com.crm.gym.workload.client.TrainerWorkloadClient;
import com.crm.gym.workload.client.TrainerWorkloadRequest;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.TimeoutException;

@Component
public class TrainerWorkloadNotifier {

    public static final String CIRCUIT_BREAKER = TrainerWorkloadClient.SERVICE_NAME;

    private static final Logger log = LoggerFactory.getLogger(TrainerWorkloadNotifier.class);

    private final TrainerWorkloadClient workloadClient;
    private final CircuitBreaker circuitBreaker;

    public TrainerWorkloadNotifier(TrainerWorkloadClient workloadClient, CircuitBreakerFactory<?, ?> factory) {
        this.workloadClient = workloadClient;
        this.circuitBreaker = factory.create(CIRCUIT_BREAKER);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWorkloadChanged(TrainerWorkloadEvent event) {
        log.debug("Sending workload to {}: trainer={}, action={}, date={}", CIRCUIT_BREAKER, event.trainerUsername(),
                event.actionType(), event.trainingDate());
        circuitBreaker.run(() -> send(event), failure -> onFailure(event, failure));
    }

    private Void send(TrainerWorkloadEvent event) {
        workloadClient.updateWorkload(TrainerWorkloadRequest.from(event));
        log.info("Workload sent to {}: trainer={}, action={}, date={}, duration={}min", CIRCUIT_BREAKER,
                event.trainerUsername(), event.actionType(), event.trainingDate(), event.trainingDuration());
        return null;
    }

    private static Void onFailure(TrainerWorkloadEvent event, Throwable failure) {
        if (failure instanceof CallNotPermittedException) {
            log.warn("Workload not sent, circuit breaker is open: trainer={}, action={}, date={}",
                    event.trainerUsername(), event.actionType(), event.trainingDate());
        } else if (isTimeout(failure)) {
            log.error("Workload not sent, {} timed out: trainer={}, action={}, date={}", CIRCUIT_BREAKER,
                    event.trainerUsername(), event.actionType(), event.trainingDate());
        } else if (failure instanceof FeignException feignException && feignException.status() > 0) {
            log.error("Workload not sent, {} answered {}: trainer={}, action={}, date={}", CIRCUIT_BREAKER,
                    feignException.status(), event.trainerUsername(), event.actionType(), event.trainingDate());
        } else {
            log.error("Workload not sent, {} is unavailable: trainer={}, action={}, date={}, cause={}",
                    CIRCUIT_BREAKER, event.trainerUsername(), event.actionType(), event.trainingDate(),
                    failure.toString());
        }
        return null;
    }

    static boolean isTimeout(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException
                    || cause instanceof TimeoutException) {
                return true;
            }
        }
        return false;
    }
}
