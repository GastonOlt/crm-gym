package com.crm.gym.dao.impl;

import com.crm.gym.config.StorageConfig;
import com.crm.gym.dao.TrainingDao;
import com.crm.gym.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class InMemoryTrainingDao extends AbstractInMemoryDao<Training> implements TrainingDao {

    public InMemoryTrainingDao() {
        super(Training.class);
    }

    @Autowired
    public void setStorage(@Qualifier(StorageConfig.TRAINING_STORAGE) Map<Long, Training> storage) {
        initStorage(storage);
    }

    @Override
    protected Long idOf(Training training) {
        return training.getTrainingId();
    }

    @Override
    protected void assignId(Training training, Long id) {
        training.setTrainingId(id);
    }
}
