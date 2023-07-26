package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.repositories.RecruitmentJobVacantRepository;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.services.HumanResourceDesignationService;
import com.edupack.hr.context.services.HumanResourceSubDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class RecruitmentJobVacantServiceImpl extends DomainServiceImpl<RecruitmentJobVacant, CreateVacant, CreateVacant>
implements RecruitmentJobVacantService {
    /* Created by knowhow on 15/11/2022 */
    private final RecruitmentJobVacantRepository recruitmentJobVacantRepository;
    private final HumanResourceDesignationService humanResourceDesignationService;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;
    private final RecruitmentJobCategoryService recruitmentJobCategoryService;

    public RecruitmentJobVacantServiceImpl(
            RecruitmentJobVacantRepository recruitmentJobVacantRepository,
            HumanResourceDesignationService humanResourceDesignationService,
            HumanResourceSubDepartmentService humanResourceSubDepartmentService,
            RecruitmentJobCategoryService recruitmentJobCategoryService) {
        super(recruitmentJobVacantRepository);
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
        this.humanResourceDesignationService = humanResourceDesignationService;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
        this.recruitmentJobCategoryService = recruitmentJobCategoryService;
    }

    @Override
    public RecruitmentJobVacant create(CreateVacant createVacant) {
        try {
            val designation = humanResourceDesignationService.findById(createVacant.getDesignation());
            val subDepartment = humanResourceSubDepartmentService.findById(createVacant.getSubDepartment());
            if(recruitmentJobVacantRepository.existsByDesignationAndSubDepartment(designation, subDepartment)){
                throw new InvalidRequestException("Job vacant already exists");
            }
            val jobCategory = recruitmentJobCategoryService.findById(createVacant.getCategory());
            val jobVacant = RecruitmentJobVacant.fromCommand(createVacant);
            System.out.println(designation);
            jobVacant.setDesignation(designation);
            jobVacant.setSubDepartment(subDepartment);
            jobVacant.setCategory(jobCategory);
            return recruitmentJobVacantRepository.save(jobVacant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentJobVacant update(CreateVacant updateVacant) {
        try {
//            validate(updateVacant);
            if(recruitmentJobVacantRepository.existsByDesignationAndIdIsNot(updateVacant.getDesignation(), updateVacant.getId())){
                throw new InvalidRequestException("Vacant already exists");
            }
            val jobVacant = findById(updateVacant.getId());
            jobVacant.update(updateVacant);
            return recruitmentJobVacantRepository.save(jobVacant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentJobVacant> getEntityClass() {
        return null;
    }
}
 