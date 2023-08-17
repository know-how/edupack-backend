package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelHistory;
import com.edupack.hostelmanagement.Repositories.HostelHistoryRepository;
import com.edupack.hostelmanagement.services.HostelHistoryService;
import com.edupack.hostelmanagement.services.HostelRoomService;
import com.edupack.hostelmanagement.services.commands.CreateHostelHistory;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.serviceImpl
 * @Date 28/7/2023
 */
@Slf4j
public class HostelHistoryServiceImpl extends DomainServiceImpl<HostelHistory, CreateHostelHistory,CreateHostelHistory>
implements HostelHistoryService {
    /* Created by knowhow on 28/7/2023 */

    private final HostelHistoryRepository hostelHistoryRepository;
    private final HostelRoomService hostelRoomService;
    private final AdmissionStudentService admissionStudentService;

    public HostelHistoryServiceImpl(HostelHistoryRepository hostelHistoryRepository, HostelRoomService hostelRoomService, AdmissionStudentService admissionStudentService) {
        super(hostelHistoryRepository);
        this.hostelHistoryRepository = hostelHistoryRepository;
        this.hostelRoomService = hostelRoomService;
        this.admissionStudentService = admissionStudentService;
    }

    @Override
    public HostelHistory create(CreateHostelHistory createHostelHistory) {
        try{
          val student = admissionStudentService.findById(createHostelHistory.getStudent());
          val room = hostelRoomService.findById(createHostelHistory.getRoom());
            val history = HostelHistory.fromCommand(createHostelHistory);
            history.setRoom(room);
            history.setStudent(student);
            return hostelHistoryRepository.save(history);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelHistory update(CreateHostelHistory updateHistory) {
        return null;
    }

    @Override
    protected Class<HostelHistory> getEntityClass() {
        return null;
    }
}
 