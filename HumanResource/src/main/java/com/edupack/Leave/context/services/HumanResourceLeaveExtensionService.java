package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveExtension;
import com.edupack.Leave.context.services.commands.CreateLeaveExtension;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services
 * @Date 20/09/2023
 */
@Service
public interface HumanResourceLeaveExtensionService extends DomainService<HumanResourceLeaveExtension, CreateLeaveExtension,CreateLeaveExtension> {
}
