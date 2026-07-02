package com.epam.gym.dao;

import com.epam.gym.model.Trainer;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data-access object for {@link Trainer} profiles.
 */
@Repository
public class TrainerDao extends AbstractHibernateDao<Trainer> {

    public TrainerDao() {
        super(Trainer.class);
    }

    public Optional<Trainer> findByUsername(String username) {
        return session()
                .createQuery("from Trainer t where t.user.username = :username", Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }
}
