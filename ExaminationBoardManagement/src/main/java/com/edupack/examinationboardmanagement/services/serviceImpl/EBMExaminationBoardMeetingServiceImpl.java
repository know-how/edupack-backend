package com.edupack.examinationboardmanagement.services.serviceImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.examinationboardmanagement.Models.EBMExaminationBoardMeeting;
import com.edupack.examinationboardmanagement.Repositories.EBMExaminationBoardMeetingRepository;
import com.edupack.examinationboardmanagement.services.EBMExaminationBoardMeetingService;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExaminationBoardMeeting;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.serviceImpl
 * @DATE : 06/22/2025
 */
@Service
public class EBMExaminationBoardMeetingServiceImpl extends DomainServiceImpl<EBMExaminationBoardMeeting,CreateEBMExaminationBoardMeeting, CreateEBMExaminationBoardMeeting> implements
        EBMExaminationBoardMeetingService {
    private final EBMExaminationBoardMeetingRepository ebmExaminationBoardMeetingRepository;
    private final UserRepository userRepository;


    public EBMExaminationBoardMeetingServiceImpl(EBMExaminationBoardMeetingRepository ebmExaminationBoardMeetingRepository, UserRepository userRepository) {
        super(ebmExaminationBoardMeetingRepository);
        this.ebmExaminationBoardMeetingRepository = ebmExaminationBoardMeetingRepository;
        this.userRepository = userRepository;
    }

    @Override
    protected Class<EBMExaminationBoardMeeting> getEntityClass() {
        return null;
    }

    @Override
    public EBMExaminationBoardMeeting create(CreateEBMExaminationBoardMeeting createEBMExaminationBoardMeeting) {
        try{
            val chairperson = userRepository.findById(createEBMExaminationBoardMeeting.getChairpeson())
                    .orElseThrow(()->new RecordNotFoundException("Chairperson user id not found"));
            val boardMeeting = EBMExaminationBoardMeeting.fromCommand(createEBMExaminationBoardMeeting);
            boardMeeting.setChairperson(chairperson);
            return ebmExaminationBoardMeetingRepository.save(boardMeeting);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EBMExaminationBoardMeeting update(CreateEBMExaminationBoardMeeting createEBMExaminationBoardMeeting) {
        try{
            val chairperson = userRepository.findById(createEBMExaminationBoardMeeting.getChairpeson())
                    .orElseThrow(()->new RecordNotFoundException("Chairperson user id not found"));
            val boardMeeting = findById(createEBMExaminationBoardMeeting.getId());
            boardMeeting.setChairperson(chairperson);
            return ebmExaminationBoardMeetingRepository.save(boardMeeting);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
