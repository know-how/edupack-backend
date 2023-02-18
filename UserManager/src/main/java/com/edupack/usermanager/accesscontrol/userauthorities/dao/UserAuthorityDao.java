package com.edupack.usermanager.accesscontrol.userauthorities.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import com.edupack.usermanager.accesscontrol.userauthorities.model.UserAuthority;
import com.edupack.usermanager.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

public interface UserAuthorityDao extends BaseDao<UserAuthority> {

    Collection<UserAuthority> findByUser(User user);

    Collection<UserAuthority> findByUser_Id(long userId);

    boolean existsByAuthorityAndUser(Authority authority, User user);

    Page<UserAuthority> findByUser_Id(long userId, Pageable pageable);
}
