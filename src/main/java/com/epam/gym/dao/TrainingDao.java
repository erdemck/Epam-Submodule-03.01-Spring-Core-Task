package com.epam.gym.dao;

import com.epam.gym.model.Trainee;
import com.epam.gym.model.Training;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Finds a trainee's trainings, filtered by the optional criteria.
     */
    public List<Training> findByTraineeCriteria(String traineeUsername, LocalDate from, LocalDate to,
                                                String trainerName, String trainingTypeName) {
        StringBuilder hql = new StringBuilder("from Training t where t.trainee.user.username = :username");
        Map<String, Object> params = new HashMap<>();
        params.put("username", traineeUsername);

        if (from != null) {
            hql.append(" and t.trainingDate >= :from");
            params.put("from", from);
        }
        if (to != null) {
            hql.append(" and t.trainingDate <= :to");
            params.put("to", to);
        }
        if (trainerName != null && !trainerName.isBlank()) {
            hql.append(" and (t.trainer.user.firstName like :trainerName"
                    + " or t.trainer.user.lastName like :trainerName)");
            params.put("trainerName", "%" + trainerName + "%");
        }
        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            hql.append(" and t.trainingType.name = :trainingType");
            params.put("trainingType", trainingTypeName);
        }
        return runQuery(hql.toString(), params);
    }

    /**
     * Finds a trainer's trainings, filtered by the optional criteria.
     */
    public List<Training> findByTrainerCriteria(String trainerUsername, LocalDate from, LocalDate to,
                                                String traineeName) {
        StringBuilder hql = new StringBuilder("from Training t where t.trainer.user.username = :username");
        Map<String, Object> params = new HashMap<>();
        params.put("username", trainerUsername);

        if (from != null) {
            hql.append(" and t.trainingDate >= :from");
            params.put("from", from);
        }
        if (to != null) {
            hql.append(" and t.trainingDate <= :to");
            params.put("to", to);
        }
        if (traineeName != null && !traineeName.isBlank()) {
            hql.append(" and (t.trainee.user.firstName like :traineeName"
                    + " or t.trainee.user.lastName like :traineeName)");
            params.put("traineeName", "%" + traineeName + "%");
        }
        return runQuery(hql.toString(), params);
    }

    private List<Training> runQuery(String hql, Map<String, Object> params) {
        Query<Training> query = session().createQuery(hql, Training.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }
}
