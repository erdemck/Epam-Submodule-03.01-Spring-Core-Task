package com.epam.gym.dao;

import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainingDaoTest {

    private TrainingDao dao;

    @BeforeEach
    void setUp() {
        dao = new TrainingDao();
        dao.setStorage(new HashMap<>());
    }

    private Training sample(String name) {
        return new Training(1L, 2L, name, TrainingType.FITNESS, LocalDate.of(2026, 1, 1), 60);
    }

    @Test
    void saveAssignsId() {
        Training saved = dao.save(sample("Morning Strength"));

        assertEquals(1L, saved.getTrainingId());
        assertTrue(dao.findById(1L).isPresent());
    }

    @Test
    void findAllReturnsEverything() {
        dao.save(sample("Morning Strength"));
        dao.save(sample("Evening Cardio"));

        assertEquals(2, dao.findAll().size());
    }
}
