package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.procurement.utilities.Entity.ProcurementConfiguration;
import com.edupack.procurement.utilities.commands.CreateProcuremnetConfiguration;
import com.edupack.procurement.utilities.repository.ProcurementConfigurationRepository;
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
public class ProcurementConfigurationServiceImpl extends DomainServiceImpl<ProcurementConfiguration, CreateProcuremnetConfiguration, CreateProcuremnetConfiguration> {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementConfigurationRepository procurementConfigurationRepository;

    public ProcurementConfigurationServiceImpl(ProcurementConfigurationRepository procurementConfigurationRepository) {
        super(procurementConfigurationRepository);
        this.procurementConfigurationRepository = procurementConfigurationRepository;
    }

    @Override
    public ProcurementConfiguration create(CreateProcuremnetConfiguration createProcuremnetConfiguration) {
        try{
            validate(createProcuremnetConfiguration);
            val configuration = ProcurementConfiguration.fromCommand(createProcuremnetConfiguration);
            return procurementConfigurationRepository.save(configuration);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementConfiguration update(CreateProcuremnetConfiguration createProcuremnetConfiguration) {
        try{
            validate(createProcuremnetConfiguration);
            val configuration = findById(createProcuremnetConfiguration.getId());
            configuration.update(createProcuremnetConfiguration);
            return procurementConfigurationRepository.save(configuration);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProcurementConfiguration> getEntityClass() {
        return null;
    }
}
 