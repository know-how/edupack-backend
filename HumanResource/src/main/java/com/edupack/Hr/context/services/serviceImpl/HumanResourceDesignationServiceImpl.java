package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Repositories.HumanResourceDesignationRepository;
import com.edupack.Hr.context.services.commands.CreateDesignation;
import com.edupack.Hr.context.services.HumanResourceDesignationService;
import com.edupack.Hr.context.services.HumanResourceEmployeeGradeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.serviceImpl
 * @Date 14/11/2022
 */
@Slf4j
@Service
public class HumanResourceDesignationServiceImpl  extends DomainServiceImpl<HumanResourceDesignation, CreateDesignation,CreateDesignation>
implements HumanResourceDesignationService {
    private final HumanResourceDesignationRepository humanResourceDesignationRepository;
    private final HumanResourceEmployeeGradeService humanResourceGradeService;

    public HumanResourceDesignationServiceImpl(HumanResourceDesignationRepository humanResourceDesignationRepository, HumanResourceEmployeeGradeService humanResourceGradeService) {
        super(humanResourceDesignationRepository);
        this.humanResourceDesignationRepository = humanResourceDesignationRepository;
        this.humanResourceGradeService = humanResourceGradeService;
    }

    @Override
    public HumanResourceDesignation create(CreateDesignation createDesignation) {
        try {
//            validate(createDesignation);
            val grade = humanResourceGradeService.findById(createDesignation.getGrade());
            if(humanResourceDesignationRepository.existsByTitle(createDesignation.getTitle())){
                throw new InvalidRequestException("Designation already exists");
            }
            val designation = HumanResourceDesignation.fromCommand(createDesignation);
            designation.setGrade(grade);
            return humanResourceDesignationRepository.save(designation);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    public HumanResourceDesignation update(CreateDesignation updateDesignation) {
        try {
            validate(updateDesignation);
            if(humanResourceDesignationRepository.existsByTitleAndIdIsNot(updateDesignation.getTitle(), updateDesignation.getId())){
                throw new InvalidRequestException("School already exists");
            }
            val designation = findById(updateDesignation.getId());
            designation.update(updateDesignation);
            return humanResourceDesignationRepository.save(designation);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceDesignation> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 14/11/2022 */
}
 