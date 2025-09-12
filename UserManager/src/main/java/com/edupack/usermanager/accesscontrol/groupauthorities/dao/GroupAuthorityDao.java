package com.edupack.usermanager.accesscontrol.groupauthorities.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.accesscontrol.groupauthorities.model.GroupAuthority;
import com.edupack.usermanager.group.Models.UserGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface GroupAuthorityDao extends BaseDao<GroupAuthority> {

    Collection<GroupAuthority> findByUserGroup(UserGroup userGroup);

    Collection<GroupAuthority> findByUserGroup_Id(long groupId);

    Page<GroupAuthority> findByUserGroup_Id(long groupId, Pageable pageable);

    boolean existsByAuthorityAndUserGroup(Authority authority, UserGroup userGroup);

}
