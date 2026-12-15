package com.edupack.filemovement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.filemovement.Model.FileDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FileDetailRepository extends BaseDao<FileDetail> {

    Optional<FileDetail> findBySerialNoIgnoreCase(String serialNo);

    boolean existsBySerialNoIgnoreCase(String serialNo);

    long countByStatus(String status);

    @Query("""
            select f from FileDetail f
            where lower(f.fileName) like lower(concat('%', :query, '%'))
               or lower(coalesce(f.fileType, '')) like lower(concat('%', :query, '%'))
               or lower(f.serialNo) like lower(concat('%', :query, '%'))
               or lower(coalesce(f.description, '')) like lower(concat('%', :query, '%'))
            """)
    Page<FileDetail> search(@Param("query") String query, Pageable pageable);
}
