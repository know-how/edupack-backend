package com.edupack.security.management.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.security.management.models.UserSecurityProfile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSecurityProfileRepository extends BaseDao<UserSecurityProfile> {

    Optional<UserSecurityProfile> findByUser_Id(Long userId);

    Optional<UserSecurityProfile> findByUser_Username(String username);

    List<UserSecurityProfile> findByDeletedFalseOrderByUser_UsernameAsc();

    long countByTwoFactorEnabledTrue();
}
