package com.crm.gym.workload.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class WorkloadFeignConfig {

    @Bean
    public RequestInterceptor workloadRequestInterceptor(ServiceTokenProvider tokenProvider) {
        return new WorkloadRequestInterceptor(tokenProvider);
    }
}
