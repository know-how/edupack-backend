package com.edupack.usermanager.group.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.group.model.UserGroup;

import java.util.Optional;

public interface GroupDao extends BaseDao<UserGroup> {

    Optional<UserGroup> findByName(String name);

    boolean existsByName(String name);

}
