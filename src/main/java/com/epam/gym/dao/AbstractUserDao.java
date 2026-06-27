package com.epam.gym.dao;

import com.epam.gym.model.User;

import java.util.Optional;

public abstract class AbstractUserDao<T extends User> extends AbstractInMemoryDao<T, Long> {

    @Override
    protected Long getId(T entity) {
        return entity.getUserId();
    }

    @Override
    protected void setId(T entity, Long id) {
        entity.setUserId(id);
    }

    @Override
    protected Long generateId() {
        return getStorage().keySet().stream().mapToLong(Long::longValue).max().orElse(0L) + 1;
    }

    public Optional<T> findByUsername(String username) {
        return getStorage().values().stream()
                .filter(user -> username.equals(user.getUsername()))
                .findFirst();
    }
}
