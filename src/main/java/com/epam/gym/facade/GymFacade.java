package com.epam.gym.facade;

import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.service.TraineeService;
import com.epam.gym.service.TrainerService;
import com.epam.gym.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Single entry point for the gym CRM operations. The three services are
 * provided through constructor injection so the facade is always built fully
 * wired and immutable.
 */
@Component
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    // --- Trainee ---

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainee updateTrainee(Trainee trainee) {
        return traineeService.update(trainee);
    }

    public void deleteTrainee(Long id) {
        traineeService.delete(id);
    }

    public Optional<Trainee> getTrainee(Long id) {
        return traineeService.findById(id);
    }

    public List<Trainee> getAllTrainees() {
        return traineeService.findAll();
    }

    public boolean authenticateTrainee(String username, String password) {
        return traineeService.authenticate(username, password);
    }

    public Trainee getTraineeByUsername(String username, String password) {
        return traineeService.getByUsername(username, password);
    }

    public void changeTraineePassword(String username, String oldPassword, String newPassword) {
        traineeService.changePassword(username, oldPassword, newPassword);
    }

    public Trainee updateTraineeProfile(String username, String password,
                                        String firstName, String lastName,
                                        LocalDate dateOfBirth, String address) {
        return traineeService.updateProfile(username, password, firstName, lastName, dateOfBirth, address);
    }

    public boolean toggleTraineeActivation(String username, String password) {
        return traineeService.toggleActivation(username, password);
    }

    public void deleteTraineeByUsername(String username, String password) {
        traineeService.deleteByUsername(username, password);
    }

    public List<Training> getTraineeTrainings(String username, String password, LocalDate from,
                                              LocalDate to, String trainerName, String trainingType) {
        return traineeService.getTrainings(username, password, from, to, trainerName, trainingType);
    }

    public Training addTraining(String username, String password, String trainerUsername,
                                String trainingName, String trainingType,
                                LocalDate trainingDate, int trainingDuration) {
        return traineeService.addTraining(username, password, trainerUsername, trainingName,
                trainingType, trainingDate, trainingDuration);
    }

    public List<Trainer> getUnassignedTrainers(String username, String password) {
        return traineeService.getUnassignedTrainers(username, password);
    }

    public Trainee updateTraineeTrainers(String username, String password, List<String> trainerUsernames) {
        return traineeService.updateTrainers(username, password, trainerUsernames);
    }

    // --- Trainer ---

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerService.update(trainer);
    }

    public Optional<Trainer> getTrainer(Long id) {
        return trainerService.findById(id);
    }

    public List<Trainer> getAllTrainers() {
        return trainerService.findAll();
    }

    public boolean authenticateTrainer(String username, String password) {
        return trainerService.authenticate(username, password);
    }

    public Trainer getTrainerByUsername(String username, String password) {
        return trainerService.getByUsername(username, password);
    }

    public Trainer updateTrainerProfile(String username, String password,
                                        String firstName, String lastName, String specialization) {
        return trainerService.updateProfile(username, password, firstName, lastName, specialization);
    }

    public boolean toggleTrainerActivation(String username, String password) {
        return trainerService.toggleActivation(username, password);
    }

    public void changeTrainerPassword(String username, String oldPassword, String newPassword) {
        trainerService.changePassword(username, oldPassword, newPassword);
    }

    public List<Training> getTrainerTrainings(String username, String password, LocalDate from,
                                              LocalDate to, String traineeName) {
        return trainerService.getTrainings(username, password, from, to, traineeName);
    }

    // --- Training ---

    public Training createTraining(Long traineeId, Long trainerId, String trainingName,
                                   String trainingType, LocalDate trainingDate, int trainingDuration) {
        return trainingService.create(traineeId, trainerId, trainingName,
                trainingType, trainingDate, trainingDuration);
    }

    public Optional<Training> getTraining(Long id) {
        return trainingService.findById(id);
    }

    public List<Training> getAllTrainings() {
        return trainingService.findAll();
    }
}
