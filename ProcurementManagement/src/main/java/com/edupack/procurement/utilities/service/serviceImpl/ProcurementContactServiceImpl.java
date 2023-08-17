package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.procurement.utilities.Entity.ProcurementContact;
import com.edupack.procurement.utilities.commands.CreateProcurementContact;
import com.edupack.procurement.utilities.repository.ProcurementContactRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
public class ProcurementContactServiceImpl extends DomainServiceImpl<ProcurementContact, CreateProcurementContact,CreateProcurementContact> {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementContactRepository procurementContactRepository;

    public ProcurementContactServiceImpl(ProcurementContactRepository procurementContactRepository) {
        super(procurementContactRepository);
        this.procurementContactRepository = procurementContactRepository;
    }

    @Override
    public ProcurementContact create(CreateProcurementContact createProcurementContact) {
        try{
            validate(createProcurementContact);
            val configuration = ProcurementContact.fromCommand(createProcurementContact);
            return procurementContactRepository.save(configuration);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementContact update(CreateProcurementContact createProcurementContact) {
        try{
            validate(createProcurementContact);
            val configuration = findById(createProcurementContact.getId());
            return procurementContactRepository.save(configuration);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<ProcurementContact> getEntityClass() {
        return null;
    }
}
 