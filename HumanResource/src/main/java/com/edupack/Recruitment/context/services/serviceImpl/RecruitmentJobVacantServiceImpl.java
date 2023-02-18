package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.repositories.RecruitmentJobVacantRepository;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
public class RecruitmentJobVacantServiceImpl extends DomainServiceImpl<RecruitmentJobVacant, CreateVacant, CreateVacant>
implements RecruitmentJobVacantService {
    /* Created by knowhow on 15/11/2022 */
    private final RecruitmentJobVacantRepository recruitmentJobVacantRepository;

    public RecruitmentJobVacantServiceImpl(RecruitmentJobVacantRepository recruitmentJobVacantRepository) {
        super(recruitmentJobVacantRepository);
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
    }

    @Override
    public RecruitmentJobVacant create(CreateVacant createVacant) {
        try {
            validate(createVacant);
            if(recruitmentJobVacantRepository.existsByTitleAndSubDepartment(createVacant.getTitle(), createVacant.getSubDepartment())){
                throw new InvalidRequestException("Category already exits");
            }
            val job_vacant = RecruitmentJobVacant.fromCommand(createVacant);
            return recruitmentJobVacantRepository.save(job_vacant);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentJobVacant update(CreateVacant updateVacant) {
        try {
            validate(updateVacant);
            if(recruitmentJobVacantRepository.existsByTitleAndIdIsNot(updateVacant.getTitle(), updateVacant.getId())){
                throw new InvalidRequestException("Vacant already exits");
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
 