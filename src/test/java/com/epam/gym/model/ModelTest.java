package com.epam.gym.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelTest {

    @Test
    void traineeHoldsAllFields() {
        Trainee trainee = new Trainee("John", "Smith", LocalDate.of(1990, 1, 1), "home");
        trainee.setUserId(1L);
        trainee.setUsername("John.Smith");
        trainee.setPassword("secret1234");
        trainee.setActive(true);
        trainee.setAddress("new address");
        trainee.setDateOfBirth(LocalDate.of(1991, 2, 2));

        assertEquals(1L, trainee.getUserId());
        assertEquals("John", trainee.getFirstName());
        assertEquals("Smith", trainee.getLastName());
        assertEquals("John.Smith", trainee.getUsername());
        assertEquals("secret1234", trainee.getPassword());
        assertTrue(trainee.isActive());
        assertEquals("new address", trainee.getAddress());
        assertEquals(LocalDate.of(1991, 2, 2), trainee.getDateOfBirth());
        assertTrue(trainee.toString().contains("John.Smith"));
    }

    @Test
    void traineeEqualityIsBasedOnId() {
        Trainee a = new Trainee();
        a.setUserId(1L);
        Trainee b = new Trainee();
        b.setUserId(1L);
        Trainee c = new Trainee();
        c.setUserId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, "not a trainee");
    }

    @Test
    void trainerHoldsAllFields() {
        Trainer trainer = new Trainer("Arnold", "Strong", TrainingType.FITNESS);
        trainer.setUserId(2L);
        trainer.setUsername("Arnold.Strong");
        trainer.setSpecialization(TrainingType.YOGA);

        assertEquals(2L, trainer.getUserId());
        assertEquals(TrainingType.YOGA, trainer.getSpecialization());
        assertTrue(trainer.toString().contains("Arnold.Strong"));
    }

    @Test
    void trainerEqualityIsBasedOnId() {
        Trainer a = new Trainer();
        a.setUserId(5L);
        Trainer b = new Trainer();
        b.setUserId(5L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Trainer());
    }

    @Test
    void trainingHoldsAllFields() {
        Training training = new Training(1L, 2L, "Morning",
                TrainingType.FITNESS, LocalDate.of(2026, 1, 1), 60);
        training.setTrainingId(9L);
        training.setTraineeId(3L);
        training.setTrainerId(4L);
        training.setTrainingName("Evening");
        training.setTrainingType(TrainingType.ZUMBA);
        training.setTrainingDate(LocalDate.of(2026, 2, 2));
        training.setTrainingDuration(45);

        assertEquals(9L, training.getTrainingId());
        assertEquals(3L, training.getTraineeId());
        assertEquals(4L, training.getTrainerId());
        assertEquals("Evening", training.getTrainingName());
        assertEquals(TrainingType.ZUMBA, training.getTrainingType());
        assertEquals(LocalDate.of(2026, 2, 2), training.getTrainingDate());
        assertEquals(45, training.getTrainingDuration());
        assertTrue(training.toString().contains("Evening"));
    }

    @Test
    void trainingEqualityIsBasedOnId() {
        Training a = new Training();
        a.setTrainingId(1L);
        Training b = new Training();
        b.setTrainingId(1L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Training());
    }
}
