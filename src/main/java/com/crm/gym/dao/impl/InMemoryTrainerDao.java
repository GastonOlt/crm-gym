package com.crm.gym.dao.impl;

import com.crm.gym.config.StorageConfig;
import com.crm.gym.dao.TrainerDao;
import com.crm.gym.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class InMemoryTrainerDao extends AbstractInMemoryDao<Trainer> implements TrainerDao {

    public InMemoryTrainerDao() {
        super(Trainer.class);
    }

    @Autowired
    public void setStorage(@Qualifier(StorageConfig.TRAINER_STORAGE) Map<Long, Trainer> storage) {
        initStorage(storage);
    }

    @Override
    protected Long idOf(Trainer trainer) {
        return trainer.getUserId();
    }

    @Override
    protected void assignId(Trainer trainer, Long id) {
        trainer.setUserId(id);
    }
}
