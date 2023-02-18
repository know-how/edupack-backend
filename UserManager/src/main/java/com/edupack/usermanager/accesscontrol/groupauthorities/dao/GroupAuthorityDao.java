package com.edupack.usermanager.accesscontrol.groupauthorities.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.accesscontrol.groupauthorities.model.GroupAuthority;
import com.edupack.usermanager.group.model.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface GroupAuthorityDao extends BaseDao<GroupAuthority> {

    Collection<GroupAuthority> findByGroup(Group group);

    Collection<GroupAuthority> findByGroup_Id(long groupId);

    Page<GroupAuthority> findByGroup_Id(long groupId, Pageable pageable);

    boolean existsByAuthorityAndGroup(Authority authority, Group group);

}
