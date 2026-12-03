package com.crm.gym.web.logging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SensitiveDataMaskerTest {

    @Test
    void maskShouldHideEveryPasswordField() {
        String payload = "{\"username\":\"John\",\"oldPassword\":\"a\\\"b\",\"newPassword\" : \"c\",\"password\":\"d\"}";

        assertEquals("{\"username\":\"John\",\"oldPassword\":\"***\",\"newPassword\" : \"***\",\"password\":\"***\"}",
                SensitiveDataMasker.mask(payload));
    }

    @Test
    void maskShouldKeepPayloadWithoutPasswords() {
        String payload = "{\"firstName\":\"John\",\"isActive\":true}";

        assertEquals(payload, SensitiveDataMasker.mask(payload));
    }

    @Test
    void maskShouldAcceptNull() {
        assertNull(SensitiveDataMasker.mask(null));
    }
}
