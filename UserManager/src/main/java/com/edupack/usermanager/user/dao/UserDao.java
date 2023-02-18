package com.edupack.usermanager.user.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.user.model.User;

import java.util.Optional;

public interface UserDao extends BaseDao<User> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

}
