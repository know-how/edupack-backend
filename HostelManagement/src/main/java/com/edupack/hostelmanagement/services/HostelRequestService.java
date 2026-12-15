package com.edupack.hostelmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services
 * @Date 28/7/2023
 */
@Service
public interface HostelRequestService extends DomainService<HostelRequest, CreateHostelRequest,CreateHostelRequest> {

    HostelRequest updateStatus(long id, HostelRequestStatus status, String adminNotes);

    HostelRequest allocate(long id, long roomId, LocalDate checkInDate, LocalDate checkOutDate, String adminNotes);
}
 