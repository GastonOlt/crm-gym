package com.crm.gym.security;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static com.crm.gym.support.TestEntities.PASSWORD;
import static com.crm.gym.support.TestEntities.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymUserDetailsServiceTest {

    private static final String USERNAME = "John.Smith";

    @Mock
    private UserDao userDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    private GymUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userDetailsService = new GymUserDetailsService(userDao, traineeDao, trainerDao);
    }

    @Test
    void shouldLoadTraineeWithItsStoredPasswordAndRole() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user(USERNAME)));
        when(traineeDao.existsByUsername(USERNAME)).thenReturn(true);

        UserDetails details = userDetailsService.loadUserByUsername(USERNAME);

        assertEquals(USERNAME, details.getUsername());
        assertEquals(PASSWORD, details.getPassword());
        assertEquals(List.of("ROLE_TRAINEE"), authorities(details));
    }

    @Test
    void shouldLoadTrainerRoleWhenUserIsNotATrainee() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user(USERNAME)));
        when(trainerDao.existsByUsername(USERNAME)).thenReturn(true);

        assertEquals(List.of("ROLE_TRAINER"), authorities(userDetailsService.loadUserByUsername(USERNAME)));
    }

    @Test
    void shouldFailWhenUserDoesNotExist() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername(USERNAME));
    }

    @Test
    void shouldFailWhenUserHasNoProfile() {
        when(userDao.findByUsername(USERNAME)).thenReturn(Optional.of(user(USERNAME)));

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername(USERNAME));
    }

    private static List<String> authorities(UserDetails details) {
        return details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }
}
