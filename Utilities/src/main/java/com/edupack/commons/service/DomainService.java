package com.edupack.commons.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface DomainService<T, C, U> {

    T findById(long id);

    void delete(long id);

    Page<T> findAll(Pageable pageable, String searchQuery);

    Page<T> findAllAndDeletedIsFalse(Pageable pageable, String searchQuery);

    /**
     * Finds and returns a paginated list of entities by a given parent ID,
     * with optional search query and 'deleted = false' filter.
     *
     * @param parentId The ID of the parent entity.
     * @param parentFieldName The name of the parent field in the entity.
     * @param pageable The pagination information.
     * @param searchQuery The search query string (optional).
     * @return A Page of entities that belong to the specified parent.
     */
    Page<T> findAllByParentId(Long parentId, String parentFieldName, Pageable pageable, String searchQuery);

    T create(C c);

    T update(U u);

    Collection<T> findAll();

    Collection<T> findAllAndDeletedIsFalse();

    T activateOrDeactivate(long id, boolean status);

//    C convertToDto(T t);

    void pseudoDelete(long id);

}
