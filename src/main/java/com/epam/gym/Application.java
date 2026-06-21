package com.epam.gym;

import com.epam.gym.config.AppConfig;
import com.epam.gym.facade.GymFacade;
import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

/**
 * Boots the Spring context and exercises the facade with a short scenario so
 * the wiring and storage initialisation can be observed end to end.
 */
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            log.info("Trainees loaded from storage: {}", facade.getAllTrainees().size());
            log.info("Trainers loaded from storage: {}", facade.getAllTrainers().size());
            log.info("Trainings loaded from storage: {}", facade.getAllTrainings().size());

            Trainee trainee = facade.createTrainee("Emily", "Clark",
                    LocalDate.of(1993, 3, 8), "21 River St");
            Trainer trainer = facade.createTrainer("David", "Lee", TrainingType.STRETCHING);

            facade.createTraining(trainee.getUserId(), trainer.getUserId(),
                    "Evening Stretch", TrainingType.STRETCHING, LocalDate.of(2026, 2, 1), 40);

            log.info("New trainee username: {}", trainee.getUsername());
            log.info("Total trainings after scenario: {}", facade.getAllTrainings().size());
        }
    }
}
