package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveCarryOver;
import com.edupack.Leave.context.services.commands.CreateLeaveCarryOver;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services
 * @Date 20/09/2023
 */
@Service
public interface HumanResourceLeaveCarryOverService extends DomainService<HumanResourceLeaveCarryOver, CreateLeaveCarryOver,CreateLeaveCarryOver> {
}
