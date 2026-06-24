package com.epam.gym;

import com.epam.gym.config.AppConfig;
import com.epam.gym.facade.GymFacade;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

/**
 * Boots the Spring context and exercises the facade with a full scenario that
 * touches every service operation so the wiring, storage initialisation and the
 * complete CRUD surface can be observed end to end.
 */
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            log.info("=== Storage seeded at start-up ===");
            log.info("Trainees loaded from storage: {}", facade.getAllTrainees().size());
            log.info("Trainers loaded from storage: {}", facade.getAllTrainers().size());
            log.info("Trainings loaded from storage: {}", facade.getAllTrainings().size());

            // --- Trainee service: create / select / update / delete ---
            log.info("=== Trainee service ===");
            Trainee trainee = facade.createTrainee("Emily", "Clark",
                    LocalDate.of(1993, 3, 8), "21 River St");
            log.info("Created trainee '{}' (id {})", trainee.getUsername(), trainee.getUserId());

            // Same name again -> username gets a serial suffix to stay unique.
            Trainee duplicate = facade.createTrainee("Emily", "Clark",
                    LocalDate.of(1990, 1, 1), "9 Lake Rd");
            log.info("Created second Emily Clark, deduplicated username: {}", duplicate.getUsername());

            facade.getTrainee(trainee.getUserId())
                    .ifPresent(found -> log.info("Selected trainee by id: {}", found));

            trainee.setAddress("99 Updated Blvd");
            Trainee updatedTrainee = facade.updateTrainee(trainee);
            log.info("Updated trainee address -> {}", updatedTrainee.getAddress());

            facade.deleteTrainee(duplicate.getUserId());
            log.info("Deleted duplicate trainee; trainees now: {}", facade.getAllTrainees().size());

            // --- Trainer service: create / select / update ---
            log.info("=== Trainer service ===");
            Trainer trainer = facade.createTrainer("David", "Lee", TrainingType.STRETCHING);
            log.info("Created trainer '{}' (id {})", trainer.getUsername(), trainer.getUserId());

            facade.getTrainer(trainer.getUserId())
                    .ifPresent(found -> log.info("Selected trainer by id: {}", found));

            trainer.setSpecialization(TrainingType.RESISTANCE);
            Trainer updatedTrainer = facade.updateTrainer(trainer);
            log.info("Updated trainer specialization -> {}", updatedTrainer.getSpecialization());

            // --- Training service: create / select ---
            log.info("=== Training service ===");
            Training training = facade.createTraining(trainee.getUserId(), trainer.getUserId(),
                    "Evening Stretch", TrainingType.STRETCHING, LocalDate.of(2026, 2, 1), 40);
            log.info("Created training '{}' (id {})", training.getTrainingName(), training.getTrainingId());

            facade.getTraining(training.getTrainingId())
                    .ifPresent(found -> log.info("Selected training by id: {}", found));

            log.info("=== Scenario complete ===");
            log.info("Final counts -> trainees: {}, trainers: {}, trainings: {}",
                    facade.getAllTrainees().size(),
                    facade.getAllTrainers().size(),
                    facade.getAllTrainings().size());
        }
    }
}
