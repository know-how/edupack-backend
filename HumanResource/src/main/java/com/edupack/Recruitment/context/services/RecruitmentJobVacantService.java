package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface RecruitmentJobVacantService extends DomainService<RecruitmentJobVacant, CreateVacant, CreateVacant> {

}
