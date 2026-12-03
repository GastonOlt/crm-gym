package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainerDao;
import com.crm.gym.model.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaTrainerDao implements TrainerDao {

    private static final Logger log = LoggerFactory.getLogger(JpaTrainerDao.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Trainer save(Trainer trainer) {
        entityManager.persist(trainer);
        log.debug("Trainer persisted with id={}", trainer.getId());
        return trainer;
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return entityManager.createQuery("""
                        select t from Trainer t
                        join fetch t.user u
                        join fetch t.specialization
                        where u.username = :username""", Trainer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Trainer> findWithTraineesByUsername(String username) {
        return entityManager.createQuery("""
                        select t from Trainer t
                        join fetch t.user u
                        join fetch t.specialization
                        left join fetch t.trainees trainee
                        left join fetch trainee.user
                        where u.username = :username""", Trainer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        return entityManager.createQuery(
                        "select count(t) from Trainer t where t.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult() > 0;
    }

    @Override
    public List<Trainer> findByUsernames(Collection<String> usernames) {
        if (usernames.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery("""
                        select t from Trainer t
                        join fetch t.user u
                        join fetch t.specialization
                        where u.username in :usernames""", Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }

    @Override
    public List<Trainer> findActiveNotAssignedToTrainee(String traineeUsername) {
        return entityManager.createQuery("""
                        select t from Trainer t
                        join fetch t.user u
                        join fetch t.specialization
                        where u.active = true
                        and t not in (
                            select assigned from Trainee trainee
                            join trainee.trainers assigned
                            where trainee.user.username = :traineeUsername)
                        order by u.username""", Trainer.class)
                .setParameter("traineeUsername", traineeUsername)
                .getResultList();
    }
}
