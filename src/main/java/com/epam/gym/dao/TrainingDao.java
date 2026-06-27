package com.epam.gym.dao;

import com.epam.gym.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class TrainingDao extends AbstractInMemoryDao<Training, Long> {

    private Map<Long, Training> storage;

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Long, Training> storage) {
        this.storage = storage;
    }

    @Override
    protected Map<Long, Training> getStorage() {
        return storage;
    }

    @Override
    protected Long getId(Training entity) {
        return entity.getTrainingId();
    }

    @Override
    protected void setId(Training entity, Long id) {
        entity.setTrainingId(id);
    }

    @Override
    protected Long generateId() {
        return storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0L) + 1;
    }
}
