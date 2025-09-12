package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.services.commands.CreateSection;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 5/11/2022
 */

@Service
public interface HumanResourceSectionService extends DomainService<HumanResourceSection, CreateSection,CreateSection> {
    /* Created by knowhow on 5/11/2022 */
    Collection<HumanResourceSection> findBySubDepartmentId(long subDepartmentId);
}
