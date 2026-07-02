package com.epam.gym;

import com.epam.gym.config.AppConfig;
import com.epam.gym.facade.GymFacade;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

/**
 * Boots the Spring context and exercises the facade against the Hibernate
 * persistence layer so the wiring and the CRUD surface can be observed end to
 * end on the embedded database.
 */
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            // --- Trainee service: create / select / update / delete ---
            log.info("=== Trainee service ===");
            Trainee trainee = facade.createTrainee("Emily", "Clark",
                    LocalDate.of(1993, 3, 8), "21 River St");
            log.info("Created trainee '{}' (id {})", trainee.getUser().getUsername(), trainee.getId());

            // Same name again -> username gets a serial suffix to stay unique.
            Trainee duplicate = facade.createTrainee("Emily", "Clark",
                    LocalDate.of(1990, 1, 1), "9 Lake Rd");
            log.info("Created second Emily Clark, deduplicated username: {}",
                    duplicate.getUser().getUsername());

            facade.getTrainee(trainee.getId())
                    .ifPresent(found -> log.info("Selected trainee by id: {}", found));

            trainee.setAddress("99 Updated Blvd");
            Trainee updatedTrainee = facade.updateTrainee(trainee);
            log.info("Updated trainee address -> {}", updatedTrainee.getAddress());

            facade.deleteTrainee(duplicate.getId());
            log.info("Deleted duplicate trainee; trainees now: {}", facade.getAllTrainees().size());

            // --- Trainer service: create / select / update ---
            log.info("=== Trainer service ===");
            Trainer trainer = facade.createTrainer("David", "Lee", "Stretching");
            log.info("Created trainer '{}' (id {})", trainer.getUser().getUsername(), trainer.getId());

            facade.getTrainer(trainer.getId())
                    .ifPresent(found -> log.info("Selected trainer by id: {}", found));

            // --- Training service: create / select ---
            log.info("=== Training service ===");
            Training training = facade.createTraining(trainee.getId(), trainer.getId(),
                    "Evening Stretch", "Stretching", LocalDate.of(2026, 2, 1), 40);
            log.info("Created training '{}' (id {})", training.getTrainingName(), training.getId());

            facade.getTraining(training.getId())
                    .ifPresent(found -> log.info("Selected training by id: {}", found));

            log.info("=== Scenario complete ===");
            log.info("Final counts -> trainees: {}, trainers: {}, trainings: {}",
                    facade.getAllTrainees().size(),
                    facade.getAllTrainers().size(),
                    facade.getAllTrainings().size());
        }
    }
}
