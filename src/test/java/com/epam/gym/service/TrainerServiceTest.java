package com.epam.gym.service;

import com.epam.gym.dao.TrainerDao;
import com.epam.gym.model.Trainer;
import com.epam.gym.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerDao trainerDao;

    @InjectMocks
    private TrainerService service;

    @BeforeEach
    void wireGenerators() {
        service.setUsernameGenerator(new UsernameGenerator());
        service.setPasswordGenerator(new PasswordGenerator());
    }

    @Test
    void createBuildsActiveProfileWithCredentials() {
        when(trainerDao.findByUsername("Arnold.Strong")).thenReturn(Optional.empty());
        when(trainerDao.save(any(Trainer.class))).thenAnswer(call -> call.getArgument(0));

        Trainer created = service.create("Arnold", "Strong", TrainingType.FITNESS);

        assertEquals("Arnold.Strong", created.getUsername());
        assertEquals(10, created.getPassword().length());
        assertEquals(TrainingType.FITNESS, created.getSpecialization());
        assertTrue(created.isActive());
    }
}
