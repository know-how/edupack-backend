package com.edupack.hostelmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hostelmanagement.Models.HostelRoom;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoom;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services
 * @Date 28/7/2023
 */
@Service
public interface HostelRoomService extends DomainService<HostelRoom, CreateHostelRoom,CreateHostelRoom> {
}
