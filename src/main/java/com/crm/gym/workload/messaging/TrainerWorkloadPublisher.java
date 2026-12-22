package com.crm.gym.workload.messaging;

import com.crm.gym.web.logging.TransactionIdFilter;
import com.crm.gym.workload.WorkloadProperties;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.slf4j.MDC;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class TrainerWorkloadPublisher {

    static final String GROUP_PROPERTY = "JMSXGroupID";
    static final String TRANSACTION_ID_PROPERTY = "transactionId";

    private final JmsTemplate jmsTemplate;
    private final String queue;

    public TrainerWorkloadPublisher(JmsTemplate jmsTemplate, WorkloadProperties properties) {
        this.jmsTemplate = jmsTemplate;
        this.queue = properties.queue();
    }

    public void publish(TrainerWorkloadMessage workload) {
        jmsTemplate.convertAndSend(queue, workload, message -> withMetadata(message, workload.username()));
    }

    private static Message withMetadata(Message message, String trainerUsername) throws JMSException {
        message.setStringProperty(GROUP_PROPERTY, trainerUsername);
        String transactionId = MDC.get(TransactionIdFilter.MDC_KEY);
        if (transactionId != null) {
            message.setStringProperty(TRANSACTION_ID_PROPERTY, transactionId);
        }
        return message;
    }
}
