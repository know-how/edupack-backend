package com.edupack.Hr.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceAsset;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HumanResourceAssetRepository extends BaseDao<HumanResourceAsset> {

    Optional<HumanResourceAsset> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdIsNot(String code, Long id);

    List<HumanResourceAsset> findAllByDeletedIsFalseOrderByNameAsc();

    @Query("select a from HumanResourceAsset a where a.deleted = false and (" +
            "lower(a.name) like lower(concat('%', :q, '%')) or " +
            "lower(a.code) like lower(concat('%', :q, '%')) or " +
            "lower(a.category) like lower(concat('%', :q, '%')) or " +
            "lower(a.serialNumber) like lower(concat('%', :q, '%')))")
    Page<HumanResourceAsset> search(@Param("q") String query, Pageable pageable);
}
