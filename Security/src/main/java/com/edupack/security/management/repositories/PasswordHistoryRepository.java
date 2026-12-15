package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.PasswordHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PasswordHistoryRepository extends BaseDao<PasswordHistory> {

    List<PasswordHistory> findByUser_IdOrderByCreatedDateDesc(Long userId, Pageable pageable);

    long countByUser_Id(Long userId);
}
