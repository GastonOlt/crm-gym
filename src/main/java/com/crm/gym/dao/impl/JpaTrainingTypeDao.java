package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaTrainingTypeDao implements TrainingTypeDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<TrainingType> findByName(String trainingTypeName) {
        return entityManager.createQuery(
                        "select t from TrainingType t where t.trainingTypeName = :name", TrainingType.class)
                .setParameter("name", trainingTypeName)
                .getResultStream()
                .findFirst();
    }
}
