package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveBalance;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveBalanceRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveBalanceService;
import com.edupack.Leave.context.services.commands.CreateLeaveBalance;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 20/09/2023
 */
@Service
@Slf4j
public class HumanResourceLeaveBalanceServiceImpl extends DomainServiceImpl<HumanResourceLeaveBalance, CreateLeaveBalance,CreateLeaveBalance> implements
        HumanResourceLeaveBalanceService {

    private final HumanResourceLeaveBalanceRepository humanResourceLeaveBalanceRepository;

    public HumanResourceLeaveBalanceServiceImpl(HumanResourceLeaveBalanceRepository humanResourceLeaveBalanceRepository) {
        super(humanResourceLeaveBalanceRepository);
        this.humanResourceLeaveBalanceRepository = humanResourceLeaveBalanceRepository;
    }

    @Override
    public HumanResourceLeaveBalance create(CreateLeaveBalance createLeaveBalance) {
        try{
            return null;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourceLeaveBalance update(CreateLeaveBalance createLeaveBalance) {
        return null;
    }

    @Override
    protected Class<HumanResourceLeaveBalance> getEntityClass() {
        return null;
    }
}
