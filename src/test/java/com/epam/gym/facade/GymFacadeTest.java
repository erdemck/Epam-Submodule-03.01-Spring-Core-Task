package com.epam.gym.facade;

import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.TrainingType;
import com.epam.gym.service.TraineeService;
import com.epam.gym.service.TrainerService;
import com.epam.gym.service.TrainingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private GymFacade facade;

    @Test
    void createTraineeDelegatesToService() {
        LocalDate dob = LocalDate.of(1990, 1, 1);

        facade.createTrainee("John", "Smith", dob, "home");

        verify(traineeService).create("John", "Smith", dob, "home");
    }

    @Test
    void createTrainerDelegatesToService() {
        facade.createTrainer("Arnold", "Strong", TrainingType.FITNESS);

        verify(trainerService).create("Arnold", "Strong", TrainingType.FITNESS);
    }

    @Test
    void createTrainingDelegatesToService() {
        LocalDate date = LocalDate.of(2026, 1, 1);

        facade.createTraining(1L, 2L, "Morning Strength", TrainingType.FITNESS, date, 60);

        verify(trainingService).create(1L, 2L, "Morning Strength", TrainingType.FITNESS, date, 60);
    }

    @Test
    void deleteTraineeDelegatesToService() {
        facade.deleteTrainee(5L);

        verify(traineeService).delete(5L);
    }

    @Test
    void readAndUpdateOperationsDelegateToServices() {
        Trainee trainee = new Trainee();

        facade.updateTrainee(trainee);
        facade.getTrainee(1L);
        facade.getAllTrainees();
        facade.getTrainer(2L);
        facade.getAllTrainers();
        facade.getTraining(3L);
        facade.getAllTrainings();

        verify(traineeService).update(trainee);
        verify(traineeService).findById(1L);
        verify(traineeService).findAll();
        verify(trainerService).findById(2L);
        verify(trainerService).findAll();
        verify(trainingService).findById(3L);
        verify(trainingService).findAll();
    }

    @Test
    void updateTrainerDelegatesToService() {
        Trainer trainer = new Trainer();

        facade.updateTrainer(trainer);

        verify(trainerService).update(trainer);
    }
}
