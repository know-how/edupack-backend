package com.edupack.commons.service;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.commons.jpa.CustomSpecificationTemplateImplBuilder;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static java.util.Objects.isNull;

@Slf4j
public abstract class DomainServiceImpl<T, C, U> implements DomainService<T, C, U> {

    protected final BaseDao<T> repository;

    public DomainServiceImpl(BaseDao<T> repository) {
        this.repository = repository;
    }

    @Override
    public T findById(long id) {
        try {
            return repository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException(getEntityClass().getSimpleName() + " record not found."));
        }catch (DataIntegrityViolationException ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("You can not delete this record is might be used by another record");
        }
    }

    @Override
    @Transactional
    public void delete(long id) {
        try {
            repository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("You can not delete this record is might be used by another record");
        }
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return; // Nothing to do
        }
        try {
            // JpaRepository provides this method out of the box. It is highly optimized.
            repository.deleteAllByIdInBatch(ids);
        } catch (DataIntegrityViolationException ex) {
            log.error("### Error during batch delete: {}", ex.getMessage());
            throw new InvalidRequestException("Cannot delete one or more records as they are referenced by other records.");
        }
    }

    @Override
    public Page<T> findAll(Pageable pageable, String searchQuery) {
        if (isNull(searchQuery))
            return repository.findAll(pageable);
        val spec = new CustomSpecificationTemplateImplBuilder<T>()
                .buildSpecification(searchQuery);
        return repository.findAll(spec, pageable);
    }

    @Override
    public Page<T> findAllAndDeletedIsFalse(Pageable pageable, String searchQuery) {

        // 1. Create the base Specification for 'deleted = false'
        // This predicate ensures that only entities where 'deleted' field is false are returned.
        // It's robust against 'deleted' being null (null is not false).
        Specification<T> deletedFalseSpec = (root, query, criteriaBuilder) ->
                criteriaBuilder.isFalse(root.get("deleted"));

        // 2. Initialize the final specification with the 'deleted = false' filter.
        // This will be the starting point for our combined filter.
        Specification<T> finalSpec = deletedFalseSpec;

        // 3. Check if a searchQuery is provided and is not empty (after trimming whitespace).
        // If it is, build the search specification and combine it with the 'deleted = false' spec.
        if (!Objects.isNull(searchQuery) && !searchQuery.trim().isEmpty()) {
            // Assuming CustomSpecificationTemplateImplBuilder correctly builds a Specification<T>
            // based on the provided search query.
            Specification<T> searchSpec = new CustomSpecificationTemplateImplBuilder<T>()
                    .buildSpecification(searchQuery);

            // Combine the 'deleted = false' specification with the search query specification
            // using a logical AND. This means both conditions must be met.
            finalSpec = finalSpec.and(searchSpec);
        }

        // 4. Execute the findAll method on the repository with the combined specification
        // and the provided Pageable object. This returns a Page of entities.
        return repository.findAll(finalSpec, pageable);
    }

    @Override
    public Page<T> findAllByParentId(Long parentId, String parentFieldName, Pageable pageable, String searchQuery) {
        // Build the specification for the parent ID and deleted status
        Specification<T> parentAndDeletedSpec = (root, query, criteriaBuilder) -> {
            Predicate parentPredicate = criteriaBuilder.equal(root.get(parentFieldName).get("id"), parentId);
            Predicate deletedPredicate = criteriaBuilder.isFalse(root.get("deleted"));
            return criteriaBuilder.and(parentPredicate, deletedPredicate);
        };

        // Combine the parent and deleted specification with the search query, if present
        Specification<T> finalSpec = parentAndDeletedSpec;
        if (!Objects.isNull(searchQuery) && !searchQuery.trim().isEmpty()) {
            Specification<T> searchSpec = new CustomSpecificationTemplateImplBuilder<T>()
                    .buildSpecification(searchQuery);
            finalSpec = finalSpec.and(searchSpec);
        }

        return repository.findAll(finalSpec, pageable);
    }

    @Override
    public Collection<T> findAll() {
        return repository.findAll();
    }

    @Override
    public Collection<T> findAllAndDeletedIsFalse() {
        Specification<T> spec = new Specification<T>() {
            @Override
            public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                if (root.get("deleted") != null){
                    return criteriaBuilder.isFalse(root.get("deleted"));
                }
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
            }
        };
        return repository.findAll(spec);
    }

    @Override
    public T activateOrDeactivate(long id, boolean status) {
        val targetEntity =repository.findById(id)
                .orElseThrow(()->new InvalidRequestException("Entity does not exist"));
        if (targetEntity.getClass().isAssignableFrom(BaseEntity.class)) {
            val entity = (BaseEntity) targetEntity;
            entity.setActive(!status);
            return repository.save((T) entity);
        }else {
            val entity = (BaseEntity) targetEntity;
            entity.setActive(!status);
            return repository.save((T) entity);
        }
    }

    @Override
    @Transactional
    public void pseudoDelete(long id) {
        val target = findById(id);
        if (target.getClass().isAssignableFrom(BaseEntity.class)) {
            val entity = (BaseEntity) target;
            entity.setDeleted(true);
            repository.save((T) entity);
        }else {
            val entity = (BaseEntity) target;
            entity.setDeleted(true);
            repository.save((T) entity);
        }

    }

    /**
     * CORRECTED: Implements soft batch delete.
     * This method updates multiple records in a single database query, setting their 'deleted' flag to true.
     * This is the most performant way to handle soft deletes for multiple items.
     */
    @Override
    @Transactional
    public void pseudoBatchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return; // Nothing to do
        }
        // This calls the custom JPQL UPDATE query we defined in the BaseDao interface.
        repository.pseudoDeleteAllByIdInBatch(ids);
    }

    @Override
    @Transactional
    public Collection<T> batchSaveOrUpdate(Collection<T> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return repository.saveAll(entities);
    }


    protected abstract Class<T> getEntityClass();
}
