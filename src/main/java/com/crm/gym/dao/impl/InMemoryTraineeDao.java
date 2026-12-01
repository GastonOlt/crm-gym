package com.crm.gym.dao.impl;

import com.crm.gym.config.StorageConfig;
import com.crm.gym.dao.TraineeDao;
import com.crm.gym.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class InMemoryTraineeDao extends AbstractInMemoryDao<Trainee> implements TraineeDao {

    public InMemoryTraineeDao() {
        super(Trainee.class);
    }

    @Autowired
    public void setStorage(@Qualifier(StorageConfig.TRAINEE_STORAGE) Map<Long, Trainee> storage) {
        initStorage(storage);
    }

    @Override
    protected Long idOf(Trainee trainee) {
        return trainee.getUserId();
    }

    @Override
    protected void assignId(Trainee trainee, Long id) {
        trainee.setUserId(id);
    }
}
