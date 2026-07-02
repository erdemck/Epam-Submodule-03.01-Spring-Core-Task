package com.epam.gym.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;


public abstract class AbstractHibernateDao<T> {

    private final Class<T> entityType;
    private SessionFactory sessionFactory;

    protected AbstractHibernateDao(Class<T> entityType) {
        this.entityType = entityType;
    }

    @Autowired
    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    protected Session session() {
        return sessionFactory.getCurrentSession();
    }

    public T save(T entity) {
        session().persist(entity);
        return entity;
    }

    public T update(T entity) {
        return session().merge(entity);
    }

    public Optional<T> findById(Long id) {
        return Optional.ofNullable(session().get(entityType, id));
    }

    public List<T> findAll() {
        return session().createQuery("from " + entityType.getName(), entityType).getResultList();
    }

    public void delete(T entity) {
        session().remove(entity);
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }
}
