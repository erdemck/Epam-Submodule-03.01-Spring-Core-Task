package com.epam.gym.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain unit checks for the entity accessors, identity semantics and string
 * representations. No persistence context is involved.
 */
class ModelTest {

    @Test
    void userHoldsAccountData() {
        User user = new User("John", "Smith");
        user.setId(1L);
        user.setUsername("John.Smith");
        user.setPassword("secret1234");
        user.setActive(true);

        assertEquals("John", user.getFirstName());
        assertEquals("Smith", user.getLastName());
        assertEquals("John.Smith", user.getUsername());
        assertEquals("secret1234", user.getPassword());
        assertTrue(user.isActive());
        assertTrue(user.toString().contains("John.Smith"));
    }

    @Test
    void traineeExposesUserAndProfile() {
        User user = new User("Emily", "Clark");
        Trainee trainee = new Trainee(user, LocalDate.of(1993, 3, 8), "21 River St");
        trainee.setId(5L);

        assertEquals(user, trainee.getUser());
        assertEquals(LocalDate.of(1993, 3, 8), trainee.getDateOfBirth());
        assertEquals("21 River St", trainee.getAddress());
        assertNotNull(trainee.getTrainers());
        assertTrue(trainee.toString().contains("Trainee"));
    }

    @Test
    void trainerExposesUserAndSpecialization() {
        User user = new User("David", "Lee");
        TrainingType type = new TrainingType("Stretching");
        type.setId(3L);
        Trainer trainer = new Trainer(user, type);
        trainer.setId(7L);

        assertEquals(user, trainer.getUser());
        assertEquals(type, trainer.getSpecialization());
        assertNotNull(trainer.getTrainees());
        assertTrue(trainer.toString().contains("Stretching"));
    }

    @Test
    void trainingLinksTraineeTrainerAndType() {
        Trainee trainee = new Trainee(new User("Emily", "Clark"), LocalDate.now(), "addr");
        trainee.setId(1L);
        Trainer trainer = new Trainer(new User("David", "Lee"), new TrainingType("Fitness"));
        trainer.setId(2L);
        TrainingType type = new TrainingType("Fitness");
        Training training = new Training(trainee, trainer, "Morning Fitness", type,
                LocalDate.of(2026, 2, 1), 45);
        training.setId(9L);

        assertEquals(trainee, training.getTrainee());
        assertEquals(trainer, training.getTrainer());
        assertEquals("Morning Fitness", training.getTrainingName());
        assertEquals(type, training.getTrainingType());
        assertEquals(LocalDate.of(2026, 2, 1), training.getTrainingDate());
        assertEquals(45, training.getTrainingDuration());
    }

    @Test
    void identityIsBasedOnId() {
        TrainingType a = new TrainingType("Yoga");
        a.setId(1L);
        TrainingType b = new TrainingType("Yoga");
        b.setId(1L);
        TrainingType c = new TrainingType("Yoga");
        c.setId(2L);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void settersAssignEveryField() {
        User user = new User();
        user.setFirstName("Nina");
        user.setLastName("Ray");
        assertEquals("Nina", user.getFirstName());
        assertEquals("Ray", user.getLastName());

        TrainingType type = new TrainingType();
        type.setName("Fitness");
        assertEquals("Fitness", type.getName());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(LocalDate.of(2000, 1, 1));
        trainee.setAddress("Main St");
        trainee.setTrainers(new java.util.HashSet<>());
        assertEquals(user, trainee.getUser());
        assertEquals("Main St", trainee.getAddress());
        assertTrue(trainee.getTrainers().isEmpty());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(type);
        trainer.setTrainees(new java.util.HashSet<>());
        assertEquals(type, trainer.getSpecialization());
        assertTrue(trainer.getTrainees().isEmpty());

        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName("Session");
        training.setTrainingType(type);
        training.setTrainingDate(LocalDate.of(2026, 5, 5));
        training.setTrainingDuration(30);
        assertEquals(trainee, training.getTrainee());
        assertEquals(trainer, training.getTrainer());
        assertEquals("Session", training.getTrainingName());
        assertEquals(30, training.getTrainingDuration());
        assertTrue(training.toString().contains("Session"));
    }

    @Test
    void equalsHandlesNullAndOtherTypes() {
        User user = new User("A", "B");
        user.setId(1L);
        assertEquals(user, user);
        assertNotEquals(user, null);
        assertNotEquals(user, "not-a-user");

        Trainee trainee = new Trainee();
        trainee.setId(1L);
        assertNotEquals(trainee, new Trainee());

        Trainer trainer = new Trainer();
        trainer.setId(1L);
        assertNotEquals(trainer, new Trainer());

        Training training = new Training();
        training.setId(1L);
        assertNotEquals(training, new Training());
    }
}
