package com.crm.gym.dao.impl;

import com.crm.gym.dao.UserDao;
import com.crm.gym.support.JpaDaoTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;

import static com.crm.gym.support.TestEntities.YOGA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JpaUserDaoTest extends JpaDaoTest {

    @Autowired
    private UserDao userDao;

    @Test
    void findUsernamesStartingWithShouldReturnTraineeAndTrainerUsernamesWithPrefix() {
        persistTrainee("John.Smith");
        persistTrainer("John.Smith1", YOGA);
        persistTrainee("Jane.Doe");

        assertEquals(Set.of("John.Smith", "John.Smith1"),
                Set.copyOf(userDao.findUsernamesStartingWith("John.Smith")));
    }

    @Test
    void findByUsernameShouldReturnUserOfAnyProfile() {
        persistTrainer("Maria.Lopez", YOGA);

        assertEquals("Maria.Lopez", userDao.findByUsername("Maria.Lopez").orElseThrow().getUsername());
    }

    @Test
    void findByUsernameShouldReturnEmptyWhenUsernameIsUnknown() {
        assertTrue(userDao.findByUsername("Unknown.User").isEmpty());
    }
}
