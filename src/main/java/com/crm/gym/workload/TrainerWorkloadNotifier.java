package com.crm.gym.workload;

import com.crm.gym.workload.messaging.TrainerWorkloadMessage;
import com.crm.gym.workload.messaging.TrainerWorkloadPublisher;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TrainerWorkloadNotifier {

    public static final String CIRCUIT_BREAKER = "workload-broker";

    private static final Logger log = LoggerFactory.getLogger(TrainerWorkloadNotifier.class);

    private final TrainerWorkloadPublisher publisher;
    private final CircuitBreaker circuitBreaker;

    public TrainerWorkloadNotifier(TrainerWorkloadPublisher publisher, CircuitBreakerFactory<?, ?> factory) {
        this.publisher = publisher;
        this.circuitBreaker = factory.create(CIRCUIT_BREAKER);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWorkloadChanged(TrainerWorkloadEvent event) {
        log.debug("Publishing workload: trainer={}, action={}, date={}", event.trainerUsername(),
                event.actionType(), event.trainingDate());
        circuitBreaker.run(() -> publish(event), failure -> onFailure(event, failure));
    }

    private Void publish(TrainerWorkloadEvent event) {
        publisher.publish(TrainerWorkloadMessage.from(event));
        log.info("Workload published: trainer={}, action={}, date={}, duration={}min", event.trainerUsername(),
                event.actionType(), event.trainingDate(), event.trainingDuration());
        return null;
    }

    private static Void onFailure(TrainerWorkloadEvent event, Throwable failure) {
        if (failure instanceof CallNotPermittedException) {
            log.warn("Workload not published, circuit breaker is open: trainer={}, action={}, date={}, duration={}min",
                    event.trainerUsername(), event.actionType(), event.trainingDate(), event.trainingDuration());
        } else {
            log.error("Workload not published: trainer={}, action={}, date={}, duration={}min, cause={}",
                    event.trainerUsername(), event.actionType(), event.trainingDate(), event.trainingDuration(),
                    failure.toString());
        }
        return null;
    }
}
