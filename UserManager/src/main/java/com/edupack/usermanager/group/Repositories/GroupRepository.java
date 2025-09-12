package com.edupack.usermanager.group.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.group.Models.UserGroup;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupRepository extends BaseDao<UserGroup> {

    Optional<UserGroup> findByName(String name);

    boolean existsByName(String name);

}
