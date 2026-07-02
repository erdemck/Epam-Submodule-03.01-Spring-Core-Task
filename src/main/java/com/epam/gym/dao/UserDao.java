package com.epam.gym.dao;

import com.epam.gym.model.User;
import org.springframework.stereotype.Repository;

/**
 * Data-access object for {@link User} accounts. Used mainly to enforce the
 * uniqueness of generated usernames across every profile.
 */
@Repository
public class UserDao extends AbstractHibernateDao<User> {

    public UserDao() {
        super(User.class);
    }

    public boolean existsByUsername(String username) {
        Long count = session()
                .createQuery("select count(u) from User u where u.username = :username", Long.class)
                .setParameter("username", username)
                .uniqueResult();
        return count != null && count > 0;
    }
}
