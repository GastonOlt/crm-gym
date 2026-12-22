package com.crm.gym.workload.messaging;

import com.crm.gym.workload.TrainerWorkloadNotifier;
import com.crm.gym.workload.WorkloadProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Configuration
@EnableConfigurationProperties(WorkloadProperties.class)
public class WorkloadMessagingConfig {

    static final String TYPE_PROPERTY = "messageType";
    static final String WORKLOAD_TYPE = "trainer-workload";

    private static final Logger log = LoggerFactory.getLogger(WorkloadMessagingConfig.class);

    @Bean
    public MessageConverter jmsMessageConverter(JsonMapper jsonMapper) {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter(jsonMapper);
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName(TYPE_PROPERTY);
        converter.setTypeIdMappings(Map.of(WORKLOAD_TYPE, TrainerWorkloadMessage.class));
        return converter;
    }

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> workloadCircuitBreakerCustomizer(
            WorkloadProperties properties) {
        CircuitBreakerConfig config = circuitBreakerConfig(properties.circuitBreaker());
        return factory -> {
            factory.configure(builder -> builder.circuitBreakerConfig(config), TrainerWorkloadNotifier.CIRCUIT_BREAKER);
            factory.addCircuitBreakerCustomizer(Customizer.once(WorkloadMessagingConfig::logStateTransitions,
                    CircuitBreaker::getName), TrainerWorkloadNotifier.CIRCUIT_BREAKER);
        };
    }

    private static CircuitBreakerConfig circuitBreakerConfig(WorkloadProperties.CircuitBreaker settings) {
        return CircuitBreakerConfig.custom()
                .slidingWindowSize(settings.slidingWindowSize())
                .minimumNumberOfCalls(settings.minimumNumberOfCalls())
                .failureRateThreshold(settings.failureRateThreshold())
                .waitDurationInOpenState(settings.waitDurationInOpenState())
                .permittedNumberOfCallsInHalfOpenState(settings.permittedCallsInHalfOpenState())
                .build();
    }

    private static void logStateTransitions(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher().onStateTransition(event -> log.warn("Circuit breaker '{}' changed: {}",
                event.getCircuitBreakerName(), event.getStateTransition()));
    }
}
