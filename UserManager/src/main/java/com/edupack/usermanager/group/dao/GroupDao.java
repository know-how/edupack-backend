package com.edupack.usermanager.group.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.group.model.Group;

import java.util.Optional;

public interface GroupDao extends BaseDao<Group> {

    Optional<Group> findByName(String name);

    boolean existsByName(String name);

}
