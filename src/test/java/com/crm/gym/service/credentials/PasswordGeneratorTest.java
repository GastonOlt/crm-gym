package com.crm.gym.service.credentials;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static com.crm.gym.service.credentials.PasswordGenerator.ALLOWED_CHARACTERS;
import static com.crm.gym.service.credentials.PasswordGenerator.PASSWORD_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    private static final long SEED = 42L;

    private PasswordGenerator passwordGenerator;

    @BeforeEach
    void setUp() {
        passwordGenerator = new PasswordGenerator();
    }

    @Test
    void generateShouldReturnTenCharactersWhenUsingSecureRandom() {
        assertEquals(PASSWORD_LENGTH, passwordGenerator.generate().length());
    }

    @Test
    void generateShouldUseOnlyAlphanumericCharacters() {
        passwordGenerator.setRandomGenerator(new Random(SEED));

        String password = passwordGenerator.generate();

        assertEquals(10, password.length());
        assertTrue(password.chars().allMatch(character -> ALLOWED_CHARACTERS.indexOf(character) >= 0));
    }

    @Test
    void generateShouldBeReproducibleWhenRandomIsSeeded() {
        PasswordGenerator sameSeedGenerator = new PasswordGenerator();
        passwordGenerator.setRandomGenerator(new Random(SEED));
        sameSeedGenerator.setRandomGenerator(new Random(SEED));

        assertEquals(passwordGenerator.generate(), sameSeedGenerator.generate());
    }

    @Test
    void generateShouldProduceDifferentPasswordsWhenCalledTwice() {
        passwordGenerator.setRandomGenerator(new Random(SEED));

        assertNotEquals(passwordGenerator.generate(), passwordGenerator.generate());
    }
}
