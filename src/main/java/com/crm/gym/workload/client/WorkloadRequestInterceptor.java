package com.crm.gym.workload.client;

import com.crm.gym.web.logging.TransactionIdFilter;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;

public class WorkloadRequestInterceptor implements RequestInterceptor {

    private static final String BEARER = "Bearer ";

    private final ServiceTokenProvider tokenProvider;

    public WorkloadRequestInterceptor(ServiceTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    public void apply(RequestTemplate template) {
        template.header(HttpHeaders.AUTHORIZATION, BEARER + tokenProvider.issueToken());
        String transactionId = MDC.get(TransactionIdFilter.MDC_KEY);
        if (transactionId != null) {
            template.header(TransactionIdFilter.HEADER, transactionId);
        }
    }
}
