package com.epam.gym;

import com.epam.gym.config.AppConfig;
import com.epam.gym.exception.AuthenticationException;
import com.epam.gym.facade.GymFacade;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests profile updates, activation toggling and hard deletion for trainees and
 * trainers.
 */
@SpringJUnitConfig(AppConfig.class)
@Transactional
class ProfileManagementIntegrationTest {

    @Autowired
    private GymFacade facade;

    private Trainee newTrainee() {
        return facade.createTrainee("Emily", "Clark", LocalDate.of(1993, 3, 8), "21 River St");
    }

    private Trainer newTrainer() {
        return facade.createTrainer("David", "Lee", "Stretching");
    }

    @Test
    void updatesTraineeProfile() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();

        facade.updateTraineeProfile(username, password, "Emily", "Clarkson",
                LocalDate.of(1990, 1, 1), "5 New Rd");

        Trainee updated = facade.getTraineeByUsername(username, password);
        assertEquals("Clarkson", updated.getUser().getLastName());
        assertEquals("5 New Rd", updated.getAddress());
        assertEquals(LocalDate.of(1990, 1, 1), updated.getDateOfBirth());
    }

    @Test
    void rejectsTraineeProfileUpdateWithWrongCredentials() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();

        assertThrows(AuthenticationException.class,
                () -> facade.updateTraineeProfile(username, "wrong", "Emily", "Clark",
                        LocalDate.of(1993, 3, 8), "21 River St"));
    }

    @Test
    void rejectsTraineeProfileUpdateWithBlankName() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();

        assertThrows(IllegalArgumentException.class,
                () -> facade.updateTraineeProfile(username, password, "", "Clark",
                        LocalDate.of(1993, 3, 8), "21 River St"));
    }

    @Test
    void updatesTrainerProfileAndSpecialization() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        facade.updateTrainerProfile(username, password, "David", "Leeson", "Resistance");

        Trainer updated = facade.getTrainerByUsername(username, password);
        assertEquals("Leeson", updated.getUser().getLastName());
        assertEquals("Resistance", updated.getSpecialization().getName());
    }

    @Test
    void rejectsTrainerProfileUpdateWithUnknownSpecialization() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        assertThrows(IllegalArgumentException.class,
                () -> facade.updateTrainerProfile(username, password, "David", "Lee", "Karate"));
    }

    @Test
    void togglesTraineeActivationBackAndForth() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();
        assertTrue(trainee.getUser().isActive());

        assertFalse(facade.toggleTraineeActivation(username, password));
        assertTrue(facade.toggleTraineeActivation(username, password));
    }

    @Test
    void togglesTrainerActivationBackAndForth() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        assertFalse(facade.toggleTrainerActivation(username, password));
        assertTrue(facade.toggleTrainerActivation(username, password));
    }

    @Test
    void hardDeletesTraineeAndCascadesTrainings() {
        Trainee trainee = newTrainee();
        Trainer trainer = newTrainer();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();
        facade.createTraining(trainee.getId(), trainer.getId(),
                "Evening Stretch", "Stretching", LocalDate.of(2026, 2, 1), 40);

        facade.deleteTraineeByUsername(username, password);

        assertTrue(facade.getTrainee(trainee.getId()).isEmpty());
        assertTrue(facade.getAllTrainings().isEmpty());
        assertTrue(facade.getTrainer(trainer.getId()).isPresent());
    }

    @Test
    void rejectsDeletionWithWrongCredentials() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();

        assertThrows(AuthenticationException.class,
                () -> facade.deleteTraineeByUsername(username, "wrong"));
    }
}
