package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.models.HumanResourceDesignation;
import com.edupack.Hr.context.services.commands.CreateDesignation;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 14/11/2022
 */
@Service
public interface HumanResourceDesignationService extends DomainService<HumanResourceDesignation, CreateDesignation, CreateDesignation> {
}
