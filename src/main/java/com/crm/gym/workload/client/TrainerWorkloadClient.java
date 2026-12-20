package com.crm.gym.workload.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = TrainerWorkloadClient.SERVICE_NAME, path = "/api/v1/trainer-workloads",
        configuration = WorkloadFeignConfig.class)
public interface TrainerWorkloadClient {

    String SERVICE_NAME = "trainer-workload-service";

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    void updateWorkload(@RequestBody TrainerWorkloadRequest request);
}
