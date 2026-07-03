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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests adding trainings, filtering training lists by criteria and managing the
 * trainee-trainer assignment.
 */
@SpringJUnitConfig(AppConfig.class)
@Transactional
class TrainingsRelationsIntegrationTest {

    @Autowired
    private GymFacade facade;

    private Trainee emily;
    private String emilyPass;

    private void setUp() {
        emily = facade.createTrainee("Emily", "Clark", LocalDate.of(1993, 3, 8), "21 River St");
        emilyPass = emily.getUser().getPassword();
    }

    private Trainer trainer(String first, String last, String specialization) {
        return facade.createTrainer(first, last, specialization);
    }

    @Test
    void addsTrainingAndAssignsTrainer() {
        setUp();
        Trainer david = trainer("David", "Lee", "Stretching");
        String username = emily.getUser().getUsername();

        facade.addTraining(username, emilyPass, david.getUser().getUsername(),
                "Evening Stretch", "Stretching", LocalDate.of(2026, 2, 1), 40);

        assertEquals(1, facade.getTraineeTrainings(username, emilyPass, null, null, null, null).size());
        List<Trainer> unassigned = facade.getUnassignedTrainers(username, emilyPass);
        assertTrue(unassigned.stream().noneMatch(t -> t.getId().equals(david.getId())));
    }

    @Test
    void filtersTraineeTrainingsByCriteria() {
        setUp();
        String username = emily.getUser().getUsername();
        Trainer david = trainer("David", "Lee", "Stretching");
        Trainer sara = trainer("Sara", "Fox", "Yoga");

        facade.addTraining(username, emilyPass, david.getUser().getUsername(),
                "Stretch", "Stretching", LocalDate.of(2026, 2, 1), 40);
        facade.addTraining(username, emilyPass, sara.getUser().getUsername(),
                "Yoga Flow", "Yoga", LocalDate.of(2026, 3, 1), 60);

        assertEquals(2, facade.getTraineeTrainings(username, emilyPass, null, null, null, null).size());
        assertEquals(1, facade.getTraineeTrainings(username, emilyPass, null, null, "David", null).size());
        assertEquals(1, facade.getTraineeTrainings(username, emilyPass, null, null, null, "Yoga").size());
        assertEquals(1, facade.getTraineeTrainings(username, emilyPass,
                LocalDate.of(2026, 2, 15), null, null, null).size());
    }

    @Test
    void filtersTrainerTrainingsByCriteria() {
        setUp();
        String traineeUsername = emily.getUser().getUsername();
        Trainer david = trainer("David", "Lee", "Stretching");
        String davidUsername = david.getUser().getUsername();
        String davidPass = david.getUser().getPassword();

        facade.addTraining(traineeUsername, emilyPass, davidUsername,
                "Stretch", "Stretching", LocalDate.of(2026, 2, 1), 40);

        assertEquals(1, facade.getTrainerTrainings(davidUsername, davidPass, null, null, null).size());
        assertEquals(1, facade.getTrainerTrainings(davidUsername, davidPass, null, null, "Emily").size());
        assertEquals(0, facade.getTrainerTrainings(davidUsername, davidPass, null, null, "Nobody").size());
    }

    @Test
    void listsUnassignedTrainers() {
        setUp();
        String username = emily.getUser().getUsername();
        Trainer david = trainer("David", "Lee", "Stretching");
        Trainer sara = trainer("Sara", "Fox", "Yoga");

        facade.updateTraineeTrainers(username, emilyPass, List.of(david.getUser().getUsername()));

        List<Trainer> unassigned = facade.getUnassignedTrainers(username, emilyPass);
        assertTrue(unassigned.stream().anyMatch(t -> t.getId().equals(sara.getId())));
        assertTrue(unassigned.stream().noneMatch(t -> t.getId().equals(david.getId())));
    }

    @Test
    void updatesTraineeTrainerList() {
        setUp();
        String username = emily.getUser().getUsername();
        Trainer david = trainer("David", "Lee", "Stretching");
        Trainer sara = trainer("Sara", "Fox", "Yoga");

        Trainee withTwo = facade.updateTraineeTrainers(username, emilyPass,
                List.of(david.getUser().getUsername(), sara.getUser().getUsername()));
        assertEquals(2, withTwo.getTrainers().size());

        Trainee withOne = facade.updateTraineeTrainers(username, emilyPass,
                List.of(david.getUser().getUsername()));
        assertEquals(1, withOne.getTrainers().size());
    }

    @Test
    void rejectsAddTrainingWithUnknownTrainer() {
        setUp();
        String username = emily.getUser().getUsername();

        assertThrows(IllegalArgumentException.class,
                () -> facade.addTraining(username, emilyPass, "Ghost.Trainer",
                        "Ghost", "Yoga", LocalDate.now(), 30));
    }

    @Test
    void rejectsTrainingListWithWrongCredentials() {
        setUp();
        String username = emily.getUser().getUsername();

        assertThrows(AuthenticationException.class,
                () -> facade.getTraineeTrainings(username, "wrong", null, null, null, null));
    }
}
