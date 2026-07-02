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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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

    @Test
    void updateRejectsUnknownTrainer() {
        Trainer trainer = new Trainer("Arnold", "Strong", TrainingType.FITNESS);
        trainer.setUserId(7L);
        when(trainerDao.findById(7L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.update(trainer));
    }

    @Test
    void updateSavesKnownTrainer() {
        Trainer trainer = new Trainer("Arnold", "Strong", TrainingType.FITNESS);
        trainer.setUserId(7L);
        when(trainerDao.findById(7L)).thenReturn(Optional.of(trainer));
        when(trainerDao.save(trainer)).thenReturn(trainer);

        assertEquals(trainer, service.update(trainer));
    }

    @Test
    void readOperationsDelegateToDao() {
        service.findById(1L);
        service.findByUsername("Arnold.Strong");
        service.findAll();

        verify(trainerDao).findById(1L);
        verify(trainerDao).findByUsername("Arnold.Strong");
        verify(trainerDao).findAll();
    }
}
