package com.edupack.usermanager.accesscontrol.authorities.service;

import com.edupack.commons.service.AbstractReaderService;
import com.edupack.usermanager.accesscontrol.authorities.dao.AuthorityDao;
import com.edupack.usermanager.accesscontrol.authorities.model.Authority;
import org.springframework.stereotype.Service;

@Service
public class AuthoritiesReaderService extends AbstractReaderService<Authority> {

    public AuthoritiesReaderService(AuthorityDao authorityDao) {
        super(authorityDao);
    }
}
