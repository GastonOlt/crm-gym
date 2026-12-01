package com.crm.gym.dao.impl;

import com.crm.gym.exception.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public abstract class AbstractInMemoryDao<T> {

    private final Logger log = LoggerFactory.getLogger(getClass());
    private final AtomicLong idSequence = new AtomicLong();
    private final Class<T> entityType;
    private Map<Long, T> storage;

    protected AbstractInMemoryDao(Class<T> entityType) {
        this.entityType = entityType;
    }
    protected void initStorage(Map<Long, T> storage) {
        this.storage = storage;
        idSequence.set(highestId(storage));
        log.debug("{} storage attached with {} records, next id={}", entityName(), storage.size(), idSequence.get() + 1);
    }

    public T save(T entity) {
        Long id = idSequence.incrementAndGet();
        assignId(entity, id);
        storage.put(id, entity);
        log.debug("{} saved with id={}", entityName(), id);
        return entity;
    }

    public T update(T entity) {
        Long id = idOf(entity);
        if (id == null || storage.replace(id, entity) == null) {
            throw new EntityNotFoundException(entityType, id);
        }
        log.debug("{} updated with id={}", entityName(), id);
        return entity;
    }

    public boolean deleteById(Long id) {
        boolean deleted = id != null && storage.remove(id) != null;
        log.debug("{} delete by id={} performed: {}", entityName(), id, deleted);
        return deleted;
    }

    public Optional<T> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    protected abstract Long idOf(T entity);
    protected abstract void assignId(T entity, Long id);

    private String entityName() {
        return entityType.getSimpleName();
    }

    private static long highestId(Map<Long, ?> storage) {
        return storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
    }
}
