package com.epam.gym.storage;

import com.epam.gym.config.AppConfig;
import com.epam.gym.dao.TraineeDao;
import com.epam.gym.dao.TrainerDao;
import com.epam.gym.dao.TrainingDao;
import com.epam.gym.model.Trainee;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageInitializerTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void seedsEveryStorageFromItsDataFile() {
        assertEquals(3, context.getBean(TraineeDao.class).findAll().size());
        assertEquals(3, context.getBean(TrainerDao.class).findAll().size());
        assertEquals(3, context.getBean(TrainingDao.class).findAll().size());
    }

    @Test
    void seededRecordsKeepTheirFields() {
        Trainee john = context.getBean(TraineeDao.class).findByUsername("John.Smith").orElseThrow();

        assertEquals("John", john.getFirstName());
        assertEquals("Smith", john.getLastName());
        assertTrue(john.isActive());
    }
}
