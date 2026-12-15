package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelComment;
import com.edupack.hostelmanagement.Repositories.HostelCommentRepository;
import com.edupack.hostelmanagement.services.HostelCommentService;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.commands.CreateHostelComment;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.serviceImpl
 * @Date 28/7/2023
 */
@Slf4j
@Service
public class HostelCommentServiceImpl extends DomainServiceImpl<HostelComment, CreateHostelComment, CreateHostelComment>
implements HostelCommentService {

    private final HostelCommentRepository hostelCommentRepository;
    private final HostelDetailsService hostelDetailsService;
    private final AdmissionStudentService admissionStudentService;

    public HostelCommentServiceImpl(HostelCommentRepository hostelCommentRepository, HostelDetailsService hostelDetailsService, AdmissionStudentService admissionStudentService) {
        super(hostelCommentRepository);
        this.hostelCommentRepository = hostelCommentRepository;
        this.hostelDetailsService = hostelDetailsService;
        this.admissionStudentService = admissionStudentService;
    }

    @Override
    public HostelComment create(CreateHostelComment createHostelComment) {
        try{
           val hostel = hostelDetailsService.findById(createHostelComment.getHostel());
           val student = admissionStudentService.findById(createHostelComment.getStudent());
            val comment = HostelComment.fromCommand(createHostelComment);
            comment.setHostel(hostel);
            comment.setStudent(student);
            return hostelCommentRepository.save(comment);

        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelComment update(CreateHostelComment updateHostelComment) {
        return null;
    }

    @Override
    protected Class<HostelComment> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 28/7/2023 */
}
 