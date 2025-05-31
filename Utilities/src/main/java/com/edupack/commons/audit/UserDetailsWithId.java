package com.edupack.commons.audit;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.security.repository
 * @DATE : 05/10/2025
 */
interface UserDetailsWithId extends UserDetails {
    Long getId();
}
