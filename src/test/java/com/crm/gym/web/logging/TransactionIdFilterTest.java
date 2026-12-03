package com.crm.gym.web.logging;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransactionIdFilterTest {

    private final TransactionIdFilter filter = new TransactionIdFilter();
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final AtomicReference<String> idDuringRequest = new AtomicReference<>();
    private final FilterChain chain = (req, res) -> idDuringRequest.set(MDC.get(TransactionIdFilter.MDC_KEY));

    @Test
    void filterShouldGenerateTransactionIdAndClearItAfterTheRequest() throws Exception {
        filter.doFilter(request, response, chain);

        String transactionId = response.getHeader(TransactionIdFilter.HEADER);
        assertDoesNotThrow(() -> UUID.fromString(transactionId));
        assertEquals(transactionId, idDuringRequest.get());
        assertNull(MDC.get(TransactionIdFilter.MDC_KEY));
    }

    @Test
    void filterShouldReuseTransactionIdReceivedFromCaller() throws Exception {
        request.addHeader(TransactionIdFilter.HEADER, "upstream-123");

        filter.doFilter(request, response, chain);

        assertEquals("upstream-123", idDuringRequest.get());
        assertEquals("upstream-123", response.getHeader(TransactionIdFilter.HEADER));
    }

    @Test
    void filterShouldReplaceUnsafeTransactionId() throws Exception {
        request.addHeader(TransactionIdFilter.HEADER, "bad id\nforged log line");

        filter.doFilter(request, response, chain);

        assertNotEquals("bad id\nforged log line", idDuringRequest.get());
        assertDoesNotThrow(() -> UUID.fromString(idDuringRequest.get()));
    }
}
