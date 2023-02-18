package com.edupack.hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.models.HumanResourceDesignation;
import com.edupack.hr.context.repositories.HumanResourceDesignationRepository;
import com.edupack.hr.context.services.Create.CreateDesignation;
import com.edupack.hr.context.services.HumanResourceDesignationService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.services.serviceImpl
 * @Date 14/11/2022
 */
@Slf4j
@Service
public class HumanResourceDesignationServiceImpl  extends DomainServiceImpl<HumanResourceDesignation, CreateDesignation,CreateDesignation>
implements HumanResourceDesignationService {
    private final HumanResourceDesignationRepository humanResourceDesignationRepository;

    public HumanResourceDesignationServiceImpl(HumanResourceDesignationRepository humanResourceDesignationRepository) {
        super(humanResourceDesignationRepository);
        this.humanResourceDesignationRepository = humanResourceDesignationRepository;
    }

    @Override
    public HumanResourceDesignation create(CreateDesignation createDesignation) {
        try {
            validate(createDesignation);
            if(humanResourceDesignationRepository.existsByTitle(createDesignation.getTitle())){
                throw new InvalidRequestException("Designation already exits");
            }
            val designation = HumanResourceDesignation.fromCommand(createDesignation);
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
                throw new InvalidRequestException("School already exits");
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
 