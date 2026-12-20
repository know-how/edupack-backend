package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.PasswordChangeRequest;

import java.util.List;
import java.util.Optional;

public interface PasswordChangeRequestRepository extends BaseDao<PasswordChangeRequest> {
    List<PasswordChangeRequest> findByDeletedFalseOrderByCreatedDateDesc();
    List<PasswordChangeRequest> findByUserIdAndDeletedFalseOrderByCreatedDateDesc(Long userId);
    Optional<PasswordChangeRequest> findFirstByUserIdAndStatusInAndDeletedFalseOrderByCreatedDateDesc(
            Long userId, List<String> statuses);
    Optional<PasswordChangeRequest> findFirstByUsernameIgnoreCaseAndStatusAndDeletedFalseOrderByCreatedDateDesc(
            String username, String status);
    long countByStatusAndDeletedFalse(String status);
}
