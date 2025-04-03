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

import java.util.Collection;
import java.util.NoSuchElementException;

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
    public Page<T> findAll(Pageable pageable, String searchQuery) {
        if (isNull(searchQuery))
            return repository.findAll(pageable);
        val spec = new CustomSpecificationTemplateImplBuilder<T>()
                .buildSpecification(searchQuery);
        return repository.findAll(spec, pageable);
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

    protected abstract Class<T> getEntityClass();
}
