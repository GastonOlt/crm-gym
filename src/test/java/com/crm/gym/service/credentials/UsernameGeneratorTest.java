package com.crm.gym.service.credentials;

import com.crm.gym.dao.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    private static final String BASE_USERNAME = "John.Smith";

    @Mock
    private UserDao userDao;

    private UsernameGenerator usernameGenerator;

    @BeforeEach
    void setUp() {
        usernameGenerator = new UsernameGenerator();
        usernameGenerator.setUserDao(userDao);
    }

    @Test
    void generateShouldJoinNamesWithDotWhenNobodyHasThem() {
        givenTakenUsernames();

        assertEquals(BASE_USERNAME, usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldAppendSerialWhenUsernameIsTaken() {
        givenTakenUsernames(BASE_USERNAME);

        assertEquals("John.Smith1", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldUseNextSerialWhenSeveralUsersHaveSameNames() {
        givenTakenUsernames(BASE_USERNAME, "John.Smith1", "John.Smith2");

        assertEquals("John.Smith3", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldReuseFirstFreeSerialWhenThereIsAGap() {
        givenTakenUsernames(BASE_USERNAME, "John.Smith2");

        assertEquals("John.Smith1", usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldIgnoreLongerNamesSharingThePrefix() {
        givenTakenUsernames("John.Smithson");

        assertEquals(BASE_USERNAME, usernameGenerator.generate("John", "Smith"));
    }

    @Test
    void generateShouldTrimNamesWhenTheyHaveSurroundingSpaces() {
        givenTakenUsernames();

        assertEquals(BASE_USERNAME, usernameGenerator.generate("  John ", " Smith  "));
    }

    private void givenTakenUsernames(String... usernames) {
        when(userDao.findUsernamesStartingWith(BASE_USERNAME)).thenReturn(List.of(usernames));
    }
}
