package com.edupack.hostelmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services
 * @Date 28/7/2023
 */
@Service
public interface HostelRequestService extends DomainService<HostelRequest, CreateHostelRequest,CreateHostelRequest> {
    /* Created by knowhow on 28/7/2023 */
}
 