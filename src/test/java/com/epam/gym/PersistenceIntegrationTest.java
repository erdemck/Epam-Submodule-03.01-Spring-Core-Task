package com.epam.gym;

import com.epam.gym.config.AppConfig;
import com.epam.gym.dao.TrainingTypeDao;
import com.epam.gym.facade.GymFacade;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.service.TraineeService;
import com.epam.gym.service.TrainerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boots the full Spring context against the embedded H2 database and exercises
 * the facade, services, DAOs and Hibernate mapping end to end. Each test runs in
 * its own transaction that is rolled back afterwards to keep the cases isolated.
 */
@SpringJUnitConfig(AppConfig.class)
@Transactional
class PersistenceIntegrationTest {

    @Autowired
    private GymFacade facade;

    @Autowired
    private TraineeService traineeService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void trainingTypesAreSeeded() {
        assertEquals(5, trainingTypeDao.findAll().size());
        assertTrue(trainingTypeDao.findByName("Yoga").isPresent());
        assertTrue(trainingTypeDao.findByName("Stretching").isPresent());
        assertTrue(trainingTypeDao.findByName("Nordic Walking").isEmpty());
    }

    @Test
    void createsTraineeWithGeneratedCredentials() {
        Trainee trainee = facade.createTrainee("Emily", "Clark",
                LocalDate.of(1993, 3, 8), "21 River St");

        assertNotNull(trainee.getId());
        assertNotNull(trainee.getUser().getId());
        assertEquals("Emily.Clark", trainee.getUser().getUsername());
        assertEquals(10, trainee.getUser().getPassword().length());
        assertTrue(trainee.getUser().isActive());

        assertTrue(facade.getTrainee(trainee.getId()).isPresent());
    }

    @Test
    void deduplicatesUsernameForSameName() {
        facade.createTrainee("Emily", "Clark", LocalDate.of(1993, 3, 8), "21 River St");
        Trainee second = facade.createTrainee("Emily", "Clark", LocalDate.of(1990, 1, 1), "9 Lake Rd");

        assertEquals("Emily.Clark1", second.getUser().getUsername());
    }

    @Test
    void updatesTraineeAddress() {
        Trainee trainee = facade.createTrainee("Anna", "Wells", LocalDate.of(1998, 6, 1), "1 Old Rd");
        trainee.setAddress("2 New Rd");

        facade.updateTrainee(trainee);

        assertEquals("2 New Rd", facade.getTrainee(trainee.getId()).orElseThrow().getAddress());
    }

    @Test
    void deletesTrainee() {
        Trainee trainee = facade.createTrainee("Mark", "Reed", LocalDate.of(1995, 2, 2), "5 Hill St");

        facade.deleteTrainee(trainee.getId());

        assertFalse(facade.getTrainee(trainee.getId()).isPresent());
    }

    @Test
    void createsTrainerWithSpecialization() {
        Trainer trainer = facade.createTrainer("David", "Lee", "Stretching");

        assertNotNull(trainer.getId());
        assertEquals("David.Lee", trainer.getUser().getUsername());
        assertEquals("Stretching", trainer.getSpecialization().getName());
        assertTrue(facade.getTrainer(trainer.getId()).isPresent());
    }

    @Test
    void createsTrainingBetweenTraineeAndTrainer() {
        Trainee trainee = facade.createTrainee("Emily", "Clark", LocalDate.of(1993, 3, 8), "21 River St");
        Trainer trainer = facade.createTrainer("David", "Lee", "Fitness");

        Training training = facade.createTraining(trainee.getId(), trainer.getId(),
                "Morning Fitness", "Fitness", LocalDate.of(2026, 2, 1), 45);

        assertNotNull(training.getId());
        assertEquals("Fitness", training.getTrainingType().getName());
        assertEquals(trainee.getId(), training.getTrainee().getId());
        assertEquals(trainer.getId(), training.getTrainer().getId());
        assertTrue(facade.getTraining(training.getId()).isPresent());
        assertEquals(1, facade.getAllTrainings().size());
    }

    @Test
    void findsTraineeByUsername() {
        Trainee trainee = facade.createTrainee("Nora", "Blake", LocalDate.of(1994, 4, 4), "8 Pine St");

        assertTrue(traineeService.findByUsername("Nora.Blake").isPresent());
        assertTrue(traineeService.findByUsername("Nobody.Here").isEmpty());
        assertEquals(trainee.getId(), traineeService.findByUsername("Nora.Blake").orElseThrow().getId());
        assertEquals(1, facade.getAllTrainees().size());
    }

    @Test
    void findsTrainerByUsername() {
        Trainer trainer = facade.createTrainer("Owen", "Grant", "Yoga");

        assertTrue(trainerService.findByUsername("Owen.Grant").isPresent());
        assertTrue(trainerService.findByUsername("Nobody.Here").isEmpty());
        assertEquals(trainer.getId(), trainerService.findByUsername("Owen.Grant").orElseThrow().getId());
        assertEquals(1, facade.getAllTrainers().size());
    }

    @Test
    void updatesTrainerSpecialization() {
        Trainer trainer = facade.createTrainer("Paula", "Reed", "Zumba");
        trainer.setSpecialization(trainingTypeDao.findByName("Resistance").orElseThrow());

        facade.updateTrainer(trainer);

        assertEquals("Resistance",
                facade.getTrainer(trainer.getId()).orElseThrow().getSpecialization().getName());
    }

    @Test
    void rejectsUpdateOfUnknownTrainer() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.updateTrainer(new Trainer()));
    }

    @Test
    void rejectsUnknownTrainingType() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.createTrainer("Sara", "Fox", "Karate"));
    }

    @Test
    void rejectsUpdateOfUnknownTrainee() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.updateTrainee(new Trainee()));
    }
}
