package com.epam.gym.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Generic in-memory CRUD repository.
 */
public abstract class AbstractInMemoryDao<T, ID> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    /** Storage bean backing this DAO wired in the concrete subclass. */
    protected abstract Map<ID, T> getStorage();

    protected abstract ID getId(T entity);

    protected abstract void setId(T entity, ID id);

    protected abstract ID generateId();

    public T save(T entity) {
        if (getId(entity) == null) {
            setId(entity, generateId());
            log.debug("Assigned new id {} to {}", getId(entity), entity.getClass().getSimpleName());
        }
        getStorage().put(getId(entity), entity);
        log.info("Stored {} with id {}", entity.getClass().getSimpleName(), getId(entity));
        return entity;
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(getStorage().get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(getStorage().values());
    }

    public void deleteById(ID id) {
        if (getStorage().remove(id) != null) {
            log.info("Deleted entity with id {}", id);
        } else {
            log.warn("Delete requested for missing id {}", id);
        }
    }
}
