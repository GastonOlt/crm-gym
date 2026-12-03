package com.crm.gym.service.impl;

import com.crm.gym.dao.TrainingTypeDao;
import com.crm.gym.model.TrainingType;
import com.crm.gym.service.TrainingTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrainingTypeServiceImpl implements TrainingTypeService {

    private static final Logger log = LoggerFactory.getLogger(TrainingTypeServiceImpl.class);

    private TrainingTypeDao trainingTypeDao;

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingType> findAll() {
        List<TrainingType> trainingTypes = trainingTypeDao.findAll();
        log.debug("Found {} training types", trainingTypes.size());
        return trainingTypes;
    }
}
