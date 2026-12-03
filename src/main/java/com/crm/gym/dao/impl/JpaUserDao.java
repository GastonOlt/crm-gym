package com.crm.gym.dao.impl;

import com.crm.gym.dao.UserDao;
import com.crm.gym.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaUserDao implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<User> findByUsername(String username) {
        return entityManager.createQuery("select u from User u where u.username = :username", User.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<String> findUsernamesStartingWith(String prefix) {
        return entityManager.createQuery(
                        "select u.username from User u where u.username like :pattern", String.class)
                .setParameter("pattern", prefix + "%")
                .getResultList();
    }
}
