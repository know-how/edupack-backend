package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.Repositories.HumanResourceDesignationRepository;
import com.edupack.Hr.context.Repositories.HumanResourceSectionRepository;
import com.edupack.Hr.context.Repositories.HumanResourceSubDepartmentRepository;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.Repositories.RecruitmentJobCategoryRepository;
import com.edupack.Recruitment.context.Repositories.RecruitmentJobVacantRepository;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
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
    private final HumanResourceDesignationRepository humanResourceDesignationRepository;
    private final HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository;
    private final RecruitmentJobCategoryRepository recruitmentJobCategoryRepository;
    private final HumanResourceSectionRepository humanResourceSectionResource;

    public RecruitmentJobVacantServiceImpl(
            RecruitmentJobVacantRepository recruitmentJobVacantRepository,
            HumanResourceDesignationRepository humanResourceDesignationRepository,
            HumanResourceSubDepartmentRepository humanResourceSubDepartmentRepository,
            RecruitmentJobCategoryRepository recruitmentJobCategoryRepository, HumanResourceSectionRepository humanResourceSectionResource) {
        super(recruitmentJobVacantRepository);
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
        this.humanResourceDesignationRepository = humanResourceDesignationRepository;
        this.humanResourceSubDepartmentRepository = humanResourceSubDepartmentRepository;
        this.recruitmentJobCategoryRepository = recruitmentJobCategoryRepository;
        this.humanResourceSectionResource = humanResourceSectionResource;
    }

    @Override
    public RecruitmentJobVacant create(CreateVacant createVacant) {
        try {
            val designation = humanResourceDesignationRepository.findById(createVacant.getDesignation())
                    .orElseThrow(()->new InvalidRequestException("Designation or position not found"));
            val subDepartment = humanResourceSubDepartmentRepository.findById(createVacant.getSubDepartment())
                    .orElseThrow(()->new InvalidRequestException("Sub department or department not found"));
            if(recruitmentJobVacantRepository.existsByDesignationAndSubDepartment(designation, subDepartment)){
                throw new InvalidRequestException("Job vacant already exists");
            }
            val jobCategory = recruitmentJobCategoryRepository.findById(createVacant.getCategory())
                    .orElseThrow(()->new InvalidRequestException("Job Category not found"));
            val jobVacant = RecruitmentJobVacant.fromCommand(createVacant);

            if (createVacant.getSection() != null) {
                val section = humanResourceSectionResource.findById(createVacant.getSection())
                        .orElseThrow(()->new InvalidRequestException("Section not found"));
                jobVacant.setDesignation(designation);
            }

            jobVacant.setDesignation(designation);
            jobVacant.setSubDepartment(subDepartment);
            jobVacant.setCategory(jobCategory);
            jobVacant.setRequired(1);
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
            val designation = humanResourceDesignationRepository.findById(updateVacant.getDesignation())
                    .orElseThrow(()->new InvalidRequestException("Designation or position not found"));
            val subDepartment = humanResourceSubDepartmentRepository.findById(updateVacant.getSubDepartment())
                    .orElseThrow(()->new InvalidRequestException("Sub department or department not found"));
            val jobVacant = findById(updateVacant.getId());
            val jobCategory = recruitmentJobCategoryRepository.findById(updateVacant.getCategory())
                    .orElseThrow(()->new InvalidRequestException("Job Category not found"));
            if(recruitmentJobVacantRepository.existsByDesignationAndIdIsNot(jobVacant.getDesignation(), updateVacant.getId())){
                throw new InvalidRequestException("Vacant already exists");
            }
            jobVacant.setDesignation(designation);
            jobVacant.setSubDepartment(subDepartment);
            jobVacant.setCategory(jobCategory);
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
 