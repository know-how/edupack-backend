package com.edupack.usermanager.user.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.user.model.Token;

import java.util.Optional;

public interface TokenRepository extends BaseDao<Token> {

    Optional<Token> findByUser_Id(long userId);

    Optional<Token> findByValue(String tokenValue);

    boolean existsByValue(String tokenValue);

}
