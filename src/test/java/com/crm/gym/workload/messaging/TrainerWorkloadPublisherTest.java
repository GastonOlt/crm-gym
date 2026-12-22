package com.crm.gym.workload.messaging;

import com.crm.gym.web.logging.TransactionIdFilter;
import com.crm.gym.workload.ActionType;
import jakarta.jms.TextMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.activemq.autoconfigure.ActiveMQAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.jms.autoconfigure.JmsAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest(classes = {WorkloadMessagingConfig.class, TrainerWorkloadPublisher.class}, properties = {
        "spring.activemq.broker-url=vm://publisher-test?broker.persistent=false&broker.useJmx=false",
        "gym.workload.queue=" + TrainerWorkloadPublisherTest.QUEUE})
@ImportAutoConfiguration({JacksonAutoConfiguration.class, ActiveMQAutoConfiguration.class, JmsAutoConfiguration.class})
class TrainerWorkloadPublisherTest {

    static final String QUEUE = "publisher.test.queue";

    private static final TrainerWorkloadMessage WORKLOAD = new TrainerWorkloadMessage("Maria.Lopez", "Maria", "Lopez",
            true, LocalDate.of(2026, 12, 15), 60, ActionType.ADD);

    @Autowired
    private TrainerWorkloadPublisher publisher;

    @Autowired
    private JmsTemplate jmsTemplate;

    @BeforeEach
    void setUp() {
        jmsTemplate.setReceiveTimeout(5000);
    }

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void workloadShouldBeSentAsJsonWithALogicalType() throws Exception {
        publisher.publish(WORKLOAD);

        TextMessage message = receive();
        JSONAssert.assertEquals("""
                {"username":"Maria.Lopez","firstName":"Maria","lastName":"Lopez","isActive":true,
                 "trainingDate":"2026-12-15","trainingDuration":60,"actionType":"ADD"}""", message.getText(), true);
        assertEquals("trainer-workload", message.getStringProperty("messageType"));
    }

    @Test
    void messageShouldBeGroupedByTrainerAndCarryTheTransactionId() throws Exception {
        MDC.put(TransactionIdFilter.MDC_KEY, "tx-42");

        publisher.publish(WORKLOAD);

        TextMessage message = receive();
        assertEquals("Maria.Lopez", message.getStringProperty("JMSXGroupID"));
        assertEquals("tx-42", message.getStringProperty("transactionId"));
    }

    @Test
    void transactionIdShouldBeOmittedWhenThereIsNone() throws Exception {
        publisher.publish(WORKLOAD);

        assertNull(receive().getStringProperty("transactionId"));
    }

    private TextMessage receive() {
        return assertInstanceOf(TextMessage.class, jmsTemplate.receive(QUEUE));
    }
}
