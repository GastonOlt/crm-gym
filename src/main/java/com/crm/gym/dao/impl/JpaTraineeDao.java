package com.crm.gym.dao.impl;

import com.crm.gym.dao.TraineeDao;
import com.crm.gym.model.Trainee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaTraineeDao implements TraineeDao {

    private static final Logger log = LoggerFactory.getLogger(JpaTraineeDao.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Trainee save(Trainee trainee) {
        entityManager.persist(trainee);
        log.debug("Trainee persisted with id={}", trainee.getId());
        return trainee;
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return entityManager.createQuery(
                        "select t from Trainee t join fetch t.user u where u.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Trainee> findWithTrainersByUsername(String username) {
        return entityManager.createQuery("""
                        select t from Trainee t
                        join fetch t.user u
                        left join fetch t.trainers trainer
                        left join fetch trainer.user
                        left join fetch trainer.specialization
                        where u.username = :username""", Trainee.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        return entityManager.createQuery(
                        "select count(t) from Trainee t where t.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult() > 0;
    }

    @Override
    public void delete(Trainee trainee) {
        entityManager.remove(trainee);
        log.debug("Trainee with id={} removed", trainee.getId());
    }
}
