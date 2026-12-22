package com.crm.gym.workload;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkloadPropertiesTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void queueShouldBeRequired(String queue) {
        assertThrows(IllegalStateException.class, () -> new WorkloadProperties(queue, null));
    }
}
