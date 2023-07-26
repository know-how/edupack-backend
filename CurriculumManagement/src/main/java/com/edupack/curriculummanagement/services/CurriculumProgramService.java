package com.edupack.curriculummanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.services.commands.CreateProgramCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 11/11/2022
 */
@Service
public interface CurriculumProgramService extends DomainService<CurriculumProgram, CreateProgramCommand,CreateProgramCommand> {
}
