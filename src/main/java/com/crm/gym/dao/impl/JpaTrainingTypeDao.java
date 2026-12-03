package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaTrainingTypeDao implements TrainingTypeDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<TrainingType> findAll() {
        return entityManager.createQuery("select t from TrainingType t order by t.id", TrainingType.class)
                .getResultList();
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        return Optional.ofNullable(entityManager.find(TrainingType.class, id));
    }
}
