package com.crm.gym.web.dto.request;

import java.time.LocalDate;

final class Periods {

    private Periods() {
    }

    static boolean isValid(LocalDate from, LocalDate to) {
        return from == null || to == null || !from.isAfter(to);
    }
}
