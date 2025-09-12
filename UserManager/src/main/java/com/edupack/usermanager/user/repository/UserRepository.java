package com.edupack.usermanager.user.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.commons.service.UserSource;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;

import java.util.Optional;

public interface UserRepository extends BaseDao<User> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsBySourceIdAndSourceType(Long sourceId, UserSourceType sourceType);

}
