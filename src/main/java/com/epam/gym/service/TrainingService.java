package com.epam.gym.service;

import com.epam.gym.dao.TrainingDao;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDao trainingDao;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    public Training create(Long traineeId, Long trainerId, String trainingName,
                           TrainingType trainingType, LocalDate trainingDate, int trainingDuration) {
        Training training = new Training(traineeId, trainerId, trainingName,
                trainingType, trainingDate, trainingDuration);
        Training saved = trainingDao.save(training);
        log.info("Created training '{}' (id {}) between trainee {} and trainer {}",
                saved.getTrainingName(), saved.getTrainingId(), traineeId, trainerId);
        return saved;
    }

    public Optional<Training> findById(Long id) {
        return trainingDao.findById(id);
    }

    public List<Training> findAll() {
        return trainingDao.findAll();
    }
}
