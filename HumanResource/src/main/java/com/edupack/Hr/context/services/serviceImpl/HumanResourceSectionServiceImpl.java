package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.Repositories.HumanResourceSectionRepository;
import com.edupack.Hr.context.services.commands.CreateSection;
import com.edupack.Hr.context.services.HumanResourceSectionService;
import com.edupack.Hr.context.services.HumanResourceSubDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.serviceImpl
 * @Date 14/11/2022
 */
@Slf4j
@Service
public class HumanResourceSectionServiceImpl extends DomainServiceImpl<HumanResourceSection, CreateSection, CreateSection>
implements HumanResourceSectionService {

    private final HumanResourceSectionRepository humanResourceSectionRepository;
    private final HumanResourceSubDepartmentService humanResourceSubDepartmentService;

    public HumanResourceSectionServiceImpl(HumanResourceSectionRepository humanResourceSectionRepository,
                                           HumanResourceSubDepartmentService humanResourceSubDepartmentService) {
        super(humanResourceSectionRepository);
        this.humanResourceSectionRepository = humanResourceSectionRepository;
        this.humanResourceSubDepartmentService = humanResourceSubDepartmentService;
    }

    @Override
    public HumanResourceSection create(CreateSection createSection) {
        try {
//            validate(createSection);
            val subDepartment = humanResourceSubDepartmentService.findById(createSection.getSubDepartment());
            if(humanResourceSectionRepository.existsByNameAndCode(createSection.getName(),createSection.getCode())){
                throw new InvalidRequestException("Section with the same name already exists");
            };
            val section = HumanResourceSection.fromCommand(createSection);
             section.setSubDepartment(subDepartment);
            return humanResourceSectionRepository.save(section);

        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    public HumanResourceSection update(CreateSection updateSection) {
        try {
            validate(updateSection);
            if(humanResourceSectionRepository.existsByNameAndIdIsNot(updateSection.getName(), updateSection.getId())){
                throw new InvalidRequestException("Section with the same name already exists");
            };
            val section = findById(updateSection.getId());
            section.update(updateSection);
            return humanResourceSectionRepository.save(section);

        }catch (InvalidRequestException ex) {
            throw ex;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceSection> getEntityClass() {
        return null;
    }

    @Override
    public Collection<HumanResourceSection> findBySubDepartmentId(long subDepartmentId) {
        try{
            return humanResourceSectionRepository.findBySubDepartment_Id(subDepartmentId);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new RuntimeException("Error getting record");
        }
    }
}
 