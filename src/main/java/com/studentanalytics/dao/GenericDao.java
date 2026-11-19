package com.studentanalytics.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic Data Access Object (DAO) interface.
 * Demonstrates:
 * - Generics: Generic interface with type parameters &lt;T, ID&gt;
 * - Type safety and standard CRUD abstraction.
 * - Optional usage for nullable query returns.
 * - Bounded type in generic method &lt;S extends T&gt;.
 *
 * @param <T> The entity type
 * @param <ID> The entity primary key type
 */
public interface GenericDao<T, ID> {

    /**
     * Persists a new entity.
     *
     * @param entity the entity to persist
     * @return the persisted entity with generated keys
     */
    T save(T entity);

    /**
     * Finds an entity by its unique identifier.
     *
     * @param id the primary key
     * @return Optional containing the entity if found, or empty Optional
     */
    Optional<T> findById(ID id);

    /**
     * Retrieves all entities.
     *
     * @return list of entities
     */
    List<T> findAll();

    /**
     * Updates an existing entity.
     *
     * @param entity the entity with updated values
     * @return true if updated successfully, false otherwise
     */
    boolean update(T entity);

    /**
     * Deletes an entity by primary key.
     *
     * @param id the primary key of the entity to delete
     * @return true if deleted, false if not found
     */
    boolean deleteById(ID id);

    /**
     * Counts the total number of records.
     *
     * @return total record count
     */
    long count();

    /**
     * Generic bounded method to save a collection of entities.
     * Demonstrates bounded generic types (&lt;S extends T&gt;).
     */
    <S extends T> List<S> saveAll(Iterable<S> entities);
}
