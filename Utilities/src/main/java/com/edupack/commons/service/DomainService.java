package com.edupack.commons.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface DomainService<T, C, U> {

    T findById(long id);

    void delete(long id);

    Page<T> findAll(Pageable pageable, String searchQuery);

    Page<T> findAllAndDeletedIsFalse(Pageable pageable, String searchQuery);

    T create(C c);

    T update(U u);

    Collection<T> findAll();

    Collection<T> findAllAndDeletedIsFalse();

    T activateOrDeactivate(long id, boolean status);

//    C convertToDto(T t);

    void pseudoDelete(long id);

}
