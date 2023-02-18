package com.edupack.hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hr.context.models.HumanResourceEmployeeGrade;
import com.edupack.hr.context.repositories.HumanResourceEmployeeGradeRepository;
import com.edupack.hr.context.services.Create.CreateGrade;
import com.edupack.hr.context.services.HumanResourceEmployeeGradeService;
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
public class HumanResourceEmployeeGradeServiceImpl extends DomainServiceImpl<HumanResourceEmployeeGrade, CreateGrade, CreateGrade>
implements HumanResourceEmployeeGradeService {
    /* Created by knowhow on 14/11/2022 */

    private final HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository;

    public HumanResourceEmployeeGradeServiceImpl(HumanResourceEmployeeGradeRepository humanResourceEmployeeGradeRepository) {
        super(humanResourceEmployeeGradeRepository);
        this.humanResourceEmployeeGradeRepository = humanResourceEmployeeGradeRepository;
    }

    @Override
    public HumanResourceEmployeeGrade create(CreateGrade createGrade) {
        try {
                validate(createGrade);
                if(humanResourceEmployeeGradeRepository.existsByGrade(createGrade.getGrade())){
                    throw new InvalidRequestException("Grade exist in the system");
                }
                val grade = HumanResourceEmployeeGrade.fromCommand(createGrade);
                return humanResourceEmployeeGradeRepository.save(grade);
            }catch (Exception ex) {
                log.error("### Error message : {}", ex.getMessage());
                log.error("### Error : ", ex);
                throw new InvalidRequestException("Error creating record");
            }
    }

    @Override
    public HumanResourceEmployeeGrade update(CreateGrade updateGrade) {
        try {
            validate(updateGrade);
            if(humanResourceEmployeeGradeRepository.existsByGradeAndIdIsNot(updateGrade.getGrade(), updateGrade.getId())){
                throw new InvalidRequestException("Grade exist in the system");
            }
            val grade = findById(updateGrade.getId());
            grade.update(updateGrade);
            return humanResourceEmployeeGradeRepository.save(grade);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceEmployeeGrade> getEntityClass() {
        return null;
    }
}
 