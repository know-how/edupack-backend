package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.repositories.RecruitmentJobCategoryRepository;
import com.edupack.Recruitment.context.services.RecruitmentJobCategoryService;
import com.edupack.Recruitment.context.services.commands.CreateJobCategory;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceDepartment;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class RecruitmentJobCategoryServiceImpl extends DomainServiceImpl<RecruitmentJobCategory, CreateJobCategory, CreateJobCategory>
implements RecruitmentJobCategoryService {
    /* Created by knowhow on 15/11/2022 */
    private final RecruitmentJobCategoryRepository recruitmentJobCategoryRepository;

    public RecruitmentJobCategoryServiceImpl(RecruitmentJobCategoryRepository recruitmentJobCategoryRepository) {
        super(recruitmentJobCategoryRepository);
        this.recruitmentJobCategoryRepository = recruitmentJobCategoryRepository;
    }

    @Override
    public RecruitmentJobCategory create(CreateJobCategory createJobCategory) {
        try {
//            validate(createJobCategory);
            if(recruitmentJobCategoryRepository.existsByCategory(createJobCategory.getCategory())){
                throw new InvalidRequestException("Category already exists");
            }
            val job_category = RecruitmentJobCategory.fromCommand(createJobCategory);
            return recruitmentJobCategoryRepository.save(job_category);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentJobCategory update(CreateJobCategory updateJobCategory) {
        try {
            validate(updateJobCategory);
            if(recruitmentJobCategoryRepository.existsByCategoryAndIdIsNot(updateJobCategory.getCategory(), updateJobCategory.getId())){
                throw new InvalidRequestException("Department already exists");
            }
            val jobCategory = findById(updateJobCategory.getId());
            jobCategory.update(updateJobCategory);
            return recruitmentJobCategoryRepository.save(jobCategory);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentJobCategory> getEntityClass() {
        return null;
    }
}

