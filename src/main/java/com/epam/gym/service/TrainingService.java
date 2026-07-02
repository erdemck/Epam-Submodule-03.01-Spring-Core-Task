package com.epam.gym.service;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingDao;
import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private final TrainingDao trainingDao;
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainingTypeDao trainingTypeDao;

    @Autowired
    public TrainingService(TrainingDao trainingDao,
                           TraineeDao traineeDao,
                           TrainerDao trainerDao,
                           TrainingTypeDao trainingTypeDao) {
        this.trainingDao = trainingDao;
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
        this.trainingTypeDao = trainingTypeDao;
    }

    @Transactional
    public Training create(Long traineeId, Long trainerId, String trainingName,
                           String trainingTypeName, LocalDate trainingDate, int trainingDuration) {
        Trainee trainee = traineeDao.findById(traineeId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown trainee: " + traineeId));
        Trainer trainer = trainerDao.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown trainer: " + trainerId));
        TrainingType trainingType = trainingTypeDao.findByName(trainingTypeName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + trainingTypeName));

        Training saved = trainingDao.save(new Training(trainee, trainer, trainingName,
                trainingType, trainingDate, trainingDuration));
        log.info("Created training '{}' (id {}) between trainee {} and trainer {}",
                saved.getTrainingName(), saved.getId(), traineeId, trainerId);
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Training> findById(Long id) {
        return trainingDao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Training> findAll() {
        return trainingDao.findAll();
    }
}
