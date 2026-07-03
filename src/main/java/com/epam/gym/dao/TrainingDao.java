package com.epam.gym.dao;

import com.epam.gym.model.Trainee;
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

    /**
     * Deletes every training that belongs to the given trainee.
     */
    public void deleteByTrainee(Trainee trainee) {
        session().createMutationQuery("delete from Training t where t.trainee = :trainee")
                .setParameter("trainee", trainee)
                .executeUpdate();
    }
}
