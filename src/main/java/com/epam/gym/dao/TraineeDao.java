package com.epam.gym.dao;

import com.epam.gym.model.Trainee;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data-access object for {@link Trainee} profiles.
 */
@Repository
public class TraineeDao extends AbstractHibernateDao<Trainee> {

    public TraineeDao() {
        super(Trainee.class);
    }

    public Optional<Trainee> findByUsername(String username) {
        return session()
                .createQuery("from Trainee t where t.user.username = :username", Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }
}
