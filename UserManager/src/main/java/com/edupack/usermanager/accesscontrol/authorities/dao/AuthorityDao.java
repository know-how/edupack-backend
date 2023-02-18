package com.edupack.usermanager.accesscontrol.authorities.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;

public interface AuthorityDao extends BaseDao<Authority> {

    boolean existsByName(String name);

}
