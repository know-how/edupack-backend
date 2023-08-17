package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.Repositories.HostelRequestRepository;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.HostelRequestService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services.serviceImpl
 * @Date 28/7/2023
 */
@Slf4j
public class HostelRequestServiceImpl extends DomainServiceImpl<HostelRequest, CreateHostelRequest,CreateHostelRequest> implements
        HostelRequestService {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRequestRepository hostelRequestRepository;
    private final HostelDetailsService hostelDetailsService;
    private final AdmissionStudentService admissionStudentService;

    public HostelRequestServiceImpl(HostelRequestRepository hostelRequestRepository, HostelDetailsService hostelDetailsService, AdmissionStudentService admissionStudentService) {
        super(hostelRequestRepository);
        this.hostelRequestRepository = hostelRequestRepository;
        this.hostelDetailsService = hostelDetailsService;
        this.admissionStudentService = admissionStudentService;
    }

    @Override
    public HostelRequest create(CreateHostelRequest createHostelRequest) {
        try{
//            validate(createHostelAmenity);
            val student = admissionStudentService.findById(createHostelRequest.getStudent());
            val hostel = hostelDetailsService.findById(createHostelRequest.getHostel());
            if(hostelRequestRepository.existsByStudentAndIs_completeFalse(student, false)){
                throw new InvalidRequestException("Request already sent");
            }
            val request = HostelRequest.fromCommand(createHostelRequest);
            request.setStudent(student);
            request.setHostel(hostel);
            return hostelRequestRepository.save(request);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HostelRequest update(CreateHostelRequest updateHostelRequest) {
        try {
//            validate(updateDepartment);

            val student = admissionStudentService.findById(updateHostelRequest.getStudent());
            val hostel = hostelDetailsService.findById(updateHostelRequest.getHostel());
            if(hostelRequestRepository.existsByStudentAndIs_completedFalseAndIdIsNot(student, false)){
                throw new InvalidRequestException("Request already exists");
            }
            val request = findById(updateHostelRequest.getId());
            request.update(updateHostelRequest );
            return hostelRequestRepository.save(request);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HostelRequest> getEntityClass() {
        return null;
    }
}
 