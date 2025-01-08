package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.procurement.utilities.Entity.ProcurementUnit;
import com.edupack.procurement.utilities.commands.CreateUnit;
import com.edupack.procurement.utilities.repository.ProcurementUnitRepository;
import com.edupack.procurement.utilities.service.ProcurementUnitService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Service
public class ProcurementUnitServiceImpl extends DomainServiceImpl<ProcurementUnit, CreateUnit, CreateUnit>
implements ProcurementUnitService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementUnitRepository procurementUnitRepository;

    public ProcurementUnitServiceImpl(ProcurementUnitRepository procurementUnitRepository) {
        super(procurementUnitRepository);
        this.procurementUnitRepository = procurementUnitRepository;
    }


    @Override
    public ProcurementUnit create(CreateUnit createUnit) {
        try{
            validate(createUnit);
            if (procurementUnitRepository.existsByName(createUnit.getName())) {
                throw new InvalidRequestException("Unit with that record exist");
            }
            val unit = ProcurementUnit.fromCommand(createUnit);
            return procurementUnitRepository.save(unit);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementUnit update(CreateUnit createUnit) {
        try{
            validate(createUnit);
            if (procurementUnitRepository.existsByNameAndIdIsNot(createUnit.getName(),createUnit.getId())) {
                throw new InvalidRequestException("Unit with that record exist");
            }
            val unit = findById(createUnit.getId());
            unit.update(createUnit);
            return procurementUnitRepository.save(unit);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<ProcurementUnit> getEntityClass() {
        return null;
    }
}
 