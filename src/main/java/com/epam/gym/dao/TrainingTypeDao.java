package com.epam.gym.dao;

import com.epam.gym.model.TrainingType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data-access object for the fixed {@link TrainingType} reference list.
 */
@Repository
public class TrainingTypeDao extends AbstractHibernateDao<TrainingType> {

    public TrainingTypeDao() {
        super(TrainingType.class);
    }

    public Optional<TrainingType> findByName(String name) {
        return session()
                .createQuery("from TrainingType t where t.name = :name", TrainingType.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }
}
