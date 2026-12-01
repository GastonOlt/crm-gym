package com.crm.gym.service.credentials;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

@Component
public class PasswordGenerator {

    public static final int PASSWORD_LENGTH = 10;
    public static final String ALLOWED_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private RandomGenerator randomGenerator = new SecureRandom();

    public void setRandomGenerator(RandomGenerator randomGenerator) {
        this.randomGenerator = randomGenerator;
    }

    public String generate() {
        return randomGenerator.ints(PASSWORD_LENGTH, 0, ALLOWED_CHARACTERS.length())
                .collect(StringBuilder::new,
                        (password, index) -> password.append(ALLOWED_CHARACTERS.charAt(index)),
                        StringBuilder::append)
                .toString();
    }
}
