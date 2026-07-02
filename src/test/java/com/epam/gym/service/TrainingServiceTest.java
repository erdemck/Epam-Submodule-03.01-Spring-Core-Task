package com.epam.gym.service;

import com.epam.gym.dao.TrainingDao;
import com.epam.gym.model.Training;
import com.epam.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingDao trainingDao;

    @InjectMocks
    private TrainingService service;

    @Test
    void createPersistsTraining() {
        when(trainingDao.save(any(Training.class))).thenAnswer(call -> call.getArgument(0));

        Training created = service.create(1L, 2L, "Morning Strength",
                TrainingType.FITNESS, LocalDate.of(2026, 1, 1), 60);

        assertEquals("Morning Strength", created.getTrainingName());
        assertEquals(1L, created.getTraineeId());
        assertEquals(2L, created.getTrainerId());
        verify(trainingDao).save(any(Training.class));
    }

    @Test
    void readOperationsDelegateToDao() {
        service.findById(1L);
        service.findAll();

        verify(trainingDao).findById(1L);
        verify(trainingDao).findAll();
    }
}
