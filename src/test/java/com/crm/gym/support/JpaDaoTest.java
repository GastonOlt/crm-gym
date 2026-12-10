package com.crm.gym.support;

import com.crm.gym.model.Trainee;
import com.crm.gym.model.Trainer;
import com.crm.gym.model.Training;
import com.crm.gym.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
public abstract class JpaDaoTest {

    @PersistenceContext
    protected EntityManager entityManager;

    protected TrainingType trainingType(String name) {
        return entityManager.createQuery("select t from TrainingType t where t.trainingTypeName = :name",
                        TrainingType.class)
                .setParameter("name", name)
                .getSingleResult();
    }

    protected Trainee persistTrainee(String username) {
        Trainee trainee = TestEntities.trainee(username);
        entityManager.persist(trainee);
        return trainee;
    }

    protected Trainer persistTrainer(String username, String specialization) {
        Trainer trainer = TestEntities.trainer(username);
        trainer.setSpecialization(trainingType(specialization));
        entityManager.persist(trainer);
        return trainer;
    }

    protected Training persistTraining(Trainee trainee, Trainer trainer, String type, LocalDate date) {
        Training training = TestEntities.training(type, date);
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType(type));
        entityManager.persist(training);
        return training;
    }

    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    protected long count(Class<?> entityType) {
        return entityManager.createQuery("select count(e) from " + entityType.getSimpleName() + " e", Long.class)
                .getSingleResult();
    }
}
