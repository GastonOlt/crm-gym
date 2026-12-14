package com.crm.gym.security;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.dao.UserDao;
import com.crm.gym.model.User;
import com.crm.gym.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GymUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(GymUserDetailsService.class);

    private final UserDao userDao;
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    public GymUserDetailsService(UserDao userDao, TraineeDao traineeDao, TrainerDao trainerDao) {
        this.userDao = userDao;
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        User user = userDao.findByUsername(username).orElseThrow(() -> {
            log.debug("User not found while loading user details: username={}", username);
            return new UsernameNotFoundException("User not found");
        });
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(resolveRole(username).name())
                .build();
    }

    private UserRole resolveRole(String username) {
        if (traineeDao.existsByUsername(username)) {
            return UserRole.TRAINEE;
        }
        if (trainerDao.existsByUsername(username)) {
            return UserRole.TRAINER;
        }
        log.error("User without trainee or trainer profile: username={}", username);
        throw new UsernameNotFoundException("User without profile");
    }
}
