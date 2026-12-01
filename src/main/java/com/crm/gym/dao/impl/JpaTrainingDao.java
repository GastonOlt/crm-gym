package com.crm.gym.dao.impl;

import com.crm.gym.dao.TrainingDao;
import com.crm.gym.dto.TraineeTrainingCriteria;
import com.crm.gym.dto.TrainerTrainingCriteria;
import com.crm.gym.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaTrainingDao implements TrainingDao {

    private static final Logger log = LoggerFactory.getLogger(JpaTrainingDao.class);

    private static final String TRAINEE_TRAININGS_QUERY = """
            select t from Training t
            join fetch t.trainee trainee join fetch trainee.user traineeUser
            join fetch t.trainer trainer join fetch trainer.user trainerUser
            join fetch t.trainingType type
            where traineeUser.username = :username
            and (cast(:fromDate as LocalDate) is null or t.trainingDate >= :fromDate)
            and (cast(:toDate as LocalDate) is null or t.trainingDate <= :toDate)
            and (:trainerUsername is null or trainerUser.username = :trainerUsername)
            and (:trainingTypeName is null or type.trainingTypeName = :trainingTypeName)
            order by t.trainingDate""";

    private static final String TRAINER_TRAININGS_QUERY = """
            select t from Training t
            join fetch t.trainee trainee join fetch trainee.user traineeUser
            join fetch t.trainer trainer join fetch trainer.user trainerUser
            join fetch t.trainingType type
            where trainerUser.username = :username
            and (cast(:fromDate as LocalDate) is null or t.trainingDate >= :fromDate)
            and (cast(:toDate as LocalDate) is null or t.trainingDate <= :toDate)
            and (:traineeUsername is null or traineeUser.username = :traineeUsername)
            order by t.trainingDate""";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Training save(Training training) {
        entityManager.persist(training);
        log.debug("Training persisted with id={}", training.getId());
        return training;
    }

    @Override
    public List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria) {
        return entityManager.createQuery(TRAINEE_TRAININGS_QUERY, Training.class)
                .setParameter("username", traineeUsername)
                .setParameter("fromDate", criteria.fromDate())
                .setParameter("toDate", criteria.toDate())
                .setParameter("trainerUsername", criteria.trainerUsername())
                .setParameter("trainingTypeName", criteria.trainingTypeName())
                .getResultList();
    }

    @Override
    public List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria) {
        return entityManager.createQuery(TRAINER_TRAININGS_QUERY, Training.class)
                .setParameter("username", trainerUsername)
                .setParameter("fromDate", criteria.fromDate())
                .setParameter("toDate", criteria.toDate())
                .setParameter("traineeUsername", criteria.traineeUsername())
                .getResultList();
    }
}
