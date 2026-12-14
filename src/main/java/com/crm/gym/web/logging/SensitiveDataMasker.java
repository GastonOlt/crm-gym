package com.crm.gym.web.logging;

import java.util.regex.Pattern;

public final class SensitiveDataMasker {

    static final String MASK = "***";

    private static final Pattern SENSITIVE_FIELD = Pattern.compile(
            "(\"[^\"]*(?:password|token)[^\"]*\"\\s*:\\s*)\"(?:[^\"\\\\]|\\\\.)*\"", Pattern.CASE_INSENSITIVE);

    private SensitiveDataMasker() {
    }

    public static String mask(String payload) {
        return payload == null ? null : SENSITIVE_FIELD.matcher(payload).replaceAll("$1\"" + MASK + "\"");
    }
}
