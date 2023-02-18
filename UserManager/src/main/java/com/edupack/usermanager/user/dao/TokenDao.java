package com.edupack.usermanager.user.dao;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.user.model.Token;

import java.util.Optional;

public interface TokenDao extends BaseDao<Token> {

    Optional<Token> findByUser_Id(long userId);

    Optional<Token> findByValue(String tokenValue);

    boolean existsByValue(String tokenValue);

}
