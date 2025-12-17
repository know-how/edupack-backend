package com.edupack.commons.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

import java.util.List;

@NoRepositoryBean
public interface BaseDao<T> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    /**
     * Custom query to perform a batch soft delete by setting the 'deleted' flag to true
     * for a given list of entity IDs.
     * The @Modifying annotation is crucial to tell Spring Data that this is an UPDATE query, not a SELECT.
     *
     * @param ids The list of entity IDs to be soft-deleted.
     */
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.deleted = true WHERE e.id IN :ids")
    void pseudoDeleteAllByIdInBatch(@Param("ids") List<Long> ids);
}
