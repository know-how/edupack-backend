package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services
 * @Date 15/09/2023
 */
@Service
public interface HumanResourceLeaveTypeService extends DomainService<HumanResourceLeaveType, CreateLeaveType,CreateLeaveType> {
}
