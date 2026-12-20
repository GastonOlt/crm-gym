package com.crm.gym.workload.client;

import com.crm.gym.web.logging.TransactionIdFilter;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadRequestInterceptorTest {

    @Mock
    private ServiceTokenProvider tokenProvider;

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void requestShouldCarryTheServiceTokenAndTheTransactionId() {
        when(tokenProvider.issueToken()).thenReturn("service-token");
        MDC.put(TransactionIdFilter.MDC_KEY, "tx-42");
        RequestTemplate template = new RequestTemplate();

        new WorkloadRequestInterceptor(tokenProvider).apply(template);

        assertEquals(List.of("Bearer service-token"), List.copyOf(template.headers().get(HttpHeaders.AUTHORIZATION)));
        assertEquals(List.of("tx-42"), List.copyOf(template.headers().get(TransactionIdFilter.HEADER)));
    }

    @Test
    void requestOutsideATransactionShouldNotCarryATransactionId() {
        when(tokenProvider.issueToken()).thenReturn("service-token");
        RequestTemplate template = new RequestTemplate();

        new WorkloadRequestInterceptor(tokenProvider).apply(template);

        assertFalse(template.headers().containsKey(TransactionIdFilter.HEADER));
    }
}
