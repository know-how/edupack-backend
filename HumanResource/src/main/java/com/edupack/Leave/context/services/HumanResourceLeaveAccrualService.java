package com.edupack.Leave.context.services;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.edupack.Leave.context.services.commands.CreateLeaveAccrual;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services
 * @Date 15/09/2023
 */
@Service
public interface HumanResourceLeaveAccrualService extends DomainService<HumanResourceLeaveAccrual, CreateLeaveAccrual,CreateLeaveAccrual> {
    Optional<HumanResourceLeaveAccrual> findByEmployeeId(Long employee);
}
