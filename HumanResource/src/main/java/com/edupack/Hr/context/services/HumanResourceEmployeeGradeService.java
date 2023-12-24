package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import com.edupack.Hr.context.services.commands.CreateGrade;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface HumanResourceEmployeeGradeService extends DomainService<HumanResourceEmployeeGrade, CreateGrade, CreateGrade> {
}
