package com.crm.gym.dao.impl;

import com.crm.gym.dao.UserDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaUserDao implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<String> findUsernamesStartingWith(String prefix) {
        return entityManager.createQuery(
                        "select u.username from User u where u.username like :pattern", String.class)
                .setParameter("pattern", prefix + "%")
                .getResultList();
    }
}
