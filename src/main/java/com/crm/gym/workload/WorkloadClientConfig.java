package com.crm.gym.workload;

import com.crm.gym.workload.client.TrainerWorkloadClient;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(clients = TrainerWorkloadClient.class)
@EnableConfigurationProperties(WorkloadProperties.class)
public class WorkloadClientConfig {

    private static final Logger log = LoggerFactory.getLogger(WorkloadClientConfig.class);

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> workloadCircuitBreakerCustomizer(
            WorkloadProperties properties) {
        CircuitBreakerConfig config = circuitBreakerConfig(properties.circuitBreaker());
        return factory -> {
            factory.configure(builder -> builder.circuitBreakerConfig(config), TrainerWorkloadNotifier.CIRCUIT_BREAKER);
            factory.addCircuitBreakerCustomizer(Customizer.once(WorkloadClientConfig::logStateTransitions,
                    CircuitBreaker::getName), TrainerWorkloadNotifier.CIRCUIT_BREAKER);
        };
    }

    static CircuitBreakerConfig circuitBreakerConfig(WorkloadProperties.CircuitBreaker settings) {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(settings.slidingWindowSize())
                .minimumNumberOfCalls(settings.minimumNumberOfCalls())
                .failureRateThreshold(settings.failureRateThreshold())
                .waitDurationInOpenState(settings.waitDurationInOpenState())
                .permittedNumberOfCallsInHalfOpenState(settings.permittedCallsInHalfOpenState())
                .build();
    }

    static void logStateTransitions(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher().onStateTransition(event -> log.warn("Circuit breaker '{}' changed: {}",
                event.getCircuitBreakerName(), event.getStateTransition()));
    }
}
