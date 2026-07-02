package com.epam.gym.service;

import com.epam.gym.dao.TraineeDao;
import com.epam.gym.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeDao traineeDao;

    @InjectMocks
    private TraineeService service;

    @BeforeEach
    void wireGenerators() {
        service.setUsernameGenerator(new UsernameGenerator());
        service.setPasswordGenerator(new PasswordGenerator());
    }

    @Test
    void createBuildsActiveProfileWithCredentials() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.empty());
        when(traineeDao.save(any(Trainee.class))).thenAnswer(call -> call.getArgument(0));

        Trainee created = service.create("John", "Smith", LocalDate.of(1990, 1, 1), "home");

        assertEquals("John.Smith", created.getUsername());
        assertEquals(10, created.getPassword().length());
        assertTrue(created.isActive());
    }

    @Test
    void createAppendsSerialWhenUsernameTaken() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(new Trainee()));
        when(traineeDao.findByUsername("John.Smith1")).thenReturn(Optional.empty());
        when(traineeDao.save(any(Trainee.class))).thenAnswer(call -> call.getArgument(0));

        Trainee created = service.create("John", "Smith", LocalDate.of(1990, 1, 1), "home");

        assertEquals("John.Smith1", created.getUsername());
    }

    @Test
    void updateRejectsUnknownTrainee() {
        Trainee trainee = new Trainee("John", "Smith", LocalDate.of(1990, 1, 1), "home");
        trainee.setUserId(7L);
        when(traineeDao.findById(7L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.update(trainee));
    }

    @Test
    void updateSavesKnownTrainee() {
        Trainee trainee = new Trainee("John", "Smith", LocalDate.of(1990, 1, 1), "home");
        trainee.setUserId(7L);
        when(traineeDao.findById(7L)).thenReturn(Optional.of(trainee));
        when(traineeDao.save(trainee)).thenReturn(trainee);

        assertEquals(trainee, service.update(trainee));
    }

    @Test
    void readAndDeleteDelegateToDao() {
        service.findById(1L);
        service.findByUsername("John.Smith");
        service.findAll();
        service.delete(1L);

        verify(traineeDao).findById(1L);
        verify(traineeDao).findByUsername("John.Smith");
        verify(traineeDao).findAll();
        verify(traineeDao).deleteById(1L);
    }
}
