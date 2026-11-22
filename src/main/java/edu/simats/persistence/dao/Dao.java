package edu.simats.persistence.dao;

import edu.simats.persistence.exception.PersistenceException;

import java.util.List;
import java.util.Optional;

/**
 * Generic Data Access Object (DAO) pattern interface.
 * Defines standard CRUD operations for domain entity T and primary key K.
 * Task A3 requirement.
 *
 * @param <T> Domain entity type
 * @param <K> Primary key identifier type
 */
public interface Dao<T, K> {

    /**
     * Persists a new entity into the underlying data store.
     * @param entity Entity to insert
     * @return Inserted entity
     */
    T insert(T entity) throws PersistenceException;

    /**
     * Retrieves an entity by its unique primary key.
     * @param id Primary key identifier
     * @return Optional containing entity if found, or empty Optional
     */
    Optional<T> findById(K id) throws PersistenceException;

    /**
     * Retrieves all entities stored in the repository.
     * @return List of all entities
     */
    List<T> findAll() throws PersistenceException;

    /**
     * Updates an existing entity's attributes.
     * @param entity Entity to update
     * @return true if updated, false if not found
     */
    boolean update(T entity) throws PersistenceException;

    /**
     * Deletes an entity by primary key.
     * @param id Primary key identifier
     * @return true if deleted, false if not found
     */
    boolean delete(K id) throws PersistenceException;
}
