package com.epam.gym.storage;

import com.epam.gym.model.Trainee;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

/**
 * Seeds the storage maps with prepared data during context start-up.
 * It hooks into each storage bean by name and reads its data file, whose
 * location comes from the external property file via a property placeholder.
 */
@Component
public class StorageInitializer implements BeanPostProcessor, EnvironmentAware, ResourceLoaderAware {

    private static final Logger log = LoggerFactory.getLogger(StorageInitializer.class);

    private Environment environment;
    private ResourceLoader resourceLoader;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        switch (beanName) {
            case "traineeStorage" -> seed("storage.trainee.file", (Map<Long, Trainee>) bean, this::parseTrainee);
            case "trainerStorage" -> seed("storage.trainer.file", (Map<Long, Trainer>) bean, this::parseTrainer);
            case "trainingStorage" -> seed("storage.training.file", (Map<Long, Training>) bean, this::parseTraining);
            default -> { /* not a storage bean, leave untouched */ }
        }
        return bean;
    }

    private <T> void seed(String pathProperty, Map<Long, T> storage, RecordParser<T> parser) {
        String location = environment.getProperty(pathProperty);
        if (location == null) {
            log.warn("No data file configured under '{}'; storage left empty", pathProperty);
            return;
        }
        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            log.warn("Data file '{}' not found; storage left empty", location);
            return;
        }
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Keyed<T> entry = parser.parse(line.split(","));
                storage.put(entry.id(), entry.value());
                loaded++;
            }
        } catch (IOException ex) {
            log.error("Failed to read data file '{}'", location, ex);
            return;
        }
        log.info("Initialised '{}' with {} record(s) from {}", pathProperty, loaded, location);
    }

    private Keyed<Trainee> parseTrainee(String[] f) {
        Trainee trainee = new Trainee(f[1].trim(), f[2].trim(),
                LocalDate.parse(f[6].trim()), f[7].trim());
        trainee.setUserId(Long.valueOf(f[0].trim()));
        trainee.setUsername(f[3].trim());
        trainee.setPassword(f[4].trim());
        trainee.setActive(Boolean.parseBoolean(f[5].trim()));
        return new Keyed<>(trainee.getUserId(), trainee);
    }

    private Keyed<Trainer> parseTrainer(String[] f) {
        Trainer trainer = new Trainer(f[1].trim(), f[2].trim(),
                TrainingType.valueOf(f[6].trim()));
        trainer.setUserId(Long.valueOf(f[0].trim()));
        trainer.setUsername(f[3].trim());
        trainer.setPassword(f[4].trim());
        trainer.setActive(Boolean.parseBoolean(f[5].trim()));
        return new Keyed<>(trainer.getUserId(), trainer);
    }

    private Keyed<Training> parseTraining(String[] f) {
        Training training = new Training(Long.valueOf(f[1].trim()), Long.valueOf(f[2].trim()),
                f[3].trim(), TrainingType.valueOf(f[4].trim()),
                LocalDate.parse(f[5].trim()), Integer.parseInt(f[6].trim()));
        training.setTrainingId(Long.valueOf(f[0].trim()));
        return new Keyed<>(training.getTrainingId(), training);
    }

    @FunctionalInterface
    private interface RecordParser<T> {
        Keyed<T> parse(String[] fields);
    }

    private record Keyed<T>(Long id, T value) {
    }
}
