package com.epam.gym.dao;

import com.epam.gym.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeDaoTest {

    private TraineeDao dao;

    @BeforeEach
    void setUp() {
        dao = new TraineeDao();
        dao.setStorage(new HashMap<>());
    }

    private Trainee sample(String first, String last) {
        return new Trainee(first, last, LocalDate.of(1990, 1, 1), "somewhere");
    }

    @Test
    void saveAssignsSequentialIds() {
        Trainee first = dao.save(sample("John", "Smith"));
        Trainee second = dao.save(sample("Jane", "Doe"));

        assertEquals(1L, first.getUserId());
        assertEquals(2L, second.getUserId());
    }

    @Test
    void saveKeepsExistingId() {
        Trainee trainee = sample("John", "Smith");
        trainee.setUserId(99L);

        dao.save(trainee);

        assertTrue(dao.findById(99L).isPresent());
    }

    @Test
    void findByUsernameReturnsMatch() {
        Trainee trainee = sample("John", "Smith");
        trainee.setUsername("John.Smith");
        dao.save(trainee);

        assertTrue(dao.findByUsername("John.Smith").isPresent());
        assertFalse(dao.findByUsername("Nobody.Here").isPresent());
    }

    @Test
    void findAllReturnsEverything() {
        dao.save(sample("John", "Smith"));
        dao.save(sample("Jane", "Doe"));

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void deleteByIdRemovesEntity() {
        Trainee trainee = dao.save(sample("John", "Smith"));

        dao.deleteById(trainee.getUserId());

        assertTrue(dao.findById(trainee.getUserId()).isEmpty());
    }
}
