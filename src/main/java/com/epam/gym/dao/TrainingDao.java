package com.epam.gym.dao;

import com.epam.gym.model.Training;
import org.springframework.stereotype.Repository;

/**
 * Data-access object for {@link Training} sessions.
 */
@Repository
public class TrainingDao extends AbstractHibernateDao<Training> {

    public TrainingDao() {
        super(Training.class);
    }
}
