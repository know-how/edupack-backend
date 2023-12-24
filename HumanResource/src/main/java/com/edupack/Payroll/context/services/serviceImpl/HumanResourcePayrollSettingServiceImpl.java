package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollSetting;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollSettingRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollSettingService;
import com.edupack.Payroll.context.services.commands.CreatePayrollSetting;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.serviceImpl
 * @Date 25/09/2023
 */
@Service
public class HumanResourcePayrollSettingServiceImpl extends DomainServiceImpl<HumanResourcePayrollSetting, CreatePayrollSetting, CreatePayrollSetting> implements
        HumanResourcePayrollSettingService {
    private final HumanResourcePayrollSettingRepository humanResourcePayrollSettingRepository;

    public HumanResourcePayrollSettingServiceImpl(HumanResourcePayrollSettingRepository humanResourcePayrollSettingRepository) {
        super(humanResourcePayrollSettingRepository);
        this.humanResourcePayrollSettingRepository = humanResourcePayrollSettingRepository;
    }

    @Override
    public HumanResourcePayrollSetting create(CreatePayrollSetting createPayrollSetting) {
        try{
            if (humanResourcePayrollSettingRepository.existsById(createPayrollSetting.getId())){
                throw new InvalidRequestException("Settings Already added");
            }
            val setting = HumanResourcePayrollSetting.fromCommand(createPayrollSetting);
            return humanResourcePayrollSettingRepository.save(setting);

        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record" + ex.getMessage());
        }
    }

    @Override
    public HumanResourcePayrollSetting update(CreatePayrollSetting createPayrollSetting) {
        try{
            val setting = findById(createPayrollSetting.getId());
            setting.update(createPayrollSetting);
            return humanResourcePayrollSettingRepository.save(setting);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record "+ ex.getMessage());
        }
    }

    @Override
    protected Class<HumanResourcePayrollSetting> getEntityClass() {
        return null;
    }
}
