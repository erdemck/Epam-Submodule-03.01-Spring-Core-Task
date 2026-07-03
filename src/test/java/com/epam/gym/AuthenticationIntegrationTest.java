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
 * Tests username and password matching, guarded profile lookup and password
 * change for trainees and trainers.
 */
@SpringJUnitConfig(AppConfig.class)
@Transactional
class AuthenticationIntegrationTest {

    @Autowired
    private GymFacade facade;

    private Trainee newTrainee() {
        return facade.createTrainee("Emily", "Clark", LocalDate.of(1993, 3, 8), "21 River St");
    }

    private Trainer newTrainer() {
        return facade.createTrainer("David", "Lee", "Stretching");
    }

    @Test
    void authenticatesTraineeWithMatchingCredentials() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();

        assertTrue(facade.authenticateTrainee(username, password));
        assertFalse(facade.authenticateTrainee(username, "wrong"));
        assertFalse(facade.authenticateTrainee("Nobody.Here", password));
    }

    @Test
    void authenticatesTrainerWithMatchingCredentials() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        assertTrue(facade.authenticateTrainer(username, password));
        assertFalse(facade.authenticateTrainer(username, "wrong"));
    }

    @Test
    void selectsTraineeByUsernameOnlyWithValidCredentials() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();

        Trainee found = facade.getTraineeByUsername(username, password);
        assertEquals(trainee.getId(), found.getId());

        assertThrows(AuthenticationException.class,
                () -> facade.getTraineeByUsername(username, "wrong"));
        assertThrows(AuthenticationException.class,
                () -> facade.getTraineeByUsername("Nobody.Here", password));
    }

    @Test
    void selectsTrainerByUsernameOnlyWithValidCredentials() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        Trainer found = facade.getTrainerByUsername(username, password);
        assertEquals(trainer.getId(), found.getId());

        assertThrows(AuthenticationException.class,
                () -> facade.getTrainerByUsername(username, "wrong"));
    }

    @Test
    void changesTraineePasswordAfterAuthentication() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String oldPassword = trainee.getUser().getPassword();

        facade.changeTraineePassword(username, oldPassword, "newSecret1");

        assertTrue(facade.authenticateTrainee(username, "newSecret1"));
        assertFalse(facade.authenticateTrainee(username, oldPassword));
    }

    @Test
    void changesTrainerPasswordAfterAuthentication() {
        Trainer trainer = newTrainer();
        String username = trainer.getUser().getUsername();
        String oldPassword = trainer.getUser().getPassword();

        facade.changeTrainerPassword(username, oldPassword, "newSecret2");

        assertTrue(facade.authenticateTrainer(username, "newSecret2"));
    }

    @Test
    void rejectsPasswordChangeWithWrongCurrentPassword() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();

        assertThrows(AuthenticationException.class,
                () -> facade.changeTraineePassword(username, "wrong", "newSecret1"));
    }

    @Test
    void rejectsBlankNewPassword() {
        Trainee trainee = newTrainee();
        String username = trainee.getUser().getUsername();
        String password = trainee.getUser().getPassword();

        assertThrows(IllegalArgumentException.class,
                () -> facade.changeTraineePassword(username, password, "  "));
    }

    @Test
    void rejectsBlankRequiredFieldsOnCreate() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.createTrainee("", "Clark", LocalDate.now(), "addr"));
        assertThrows(IllegalArgumentException.class,
                () -> facade.createTrainer("David", "  ", "Stretching"));
    }
}
