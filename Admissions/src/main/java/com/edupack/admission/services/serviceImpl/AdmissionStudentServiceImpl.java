package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 9/11/2022
 */
@Slf4j
@Service
public class AdmissionStudentServiceImpl extends DomainServiceImpl<AdmissionStudent, CreateStudentCommand, CreateStudentCommand>
implements AdmissionStudentService {
    /* Created by knowhow on 9/11/2022 */
    private final AdmissionStudentRepository admissionStudentRepository;
    private final com.edupack.utilities.ai.AiSearchService aiSearchService;

    public AdmissionStudentServiceImpl(AdmissionStudentRepository admissionStudentRepository,
                                     com.edupack.utilities.ai.AiSearchService aiSearchService){
        super(admissionStudentRepository);
        this.admissionStudentRepository= admissionStudentRepository;
        this.aiSearchService = aiSearchService;
    }

    @Override
    public AdmissionStudent create(CreateStudentCommand createStudentCommand) {
        validate(createStudentCommand);

        if (admissionStudentRepository.existsByEmailOrNationalId(createStudentCommand.getEmail(),createStudentCommand.getNationalId())) {
            throw new InvalidRequestException("User with the same email, national id and lastname [" + createStudentCommand.getEmail() + createStudentCommand.getNationalId() + "] " +
                    "already exist");
        }

        val student = AdmissionStudent.fromCommand(createStudentCommand);

        AdmissionStudent savedStudent = admissionStudentRepository.save(student);
        
        // Index for AI Search
        try {
            String description = "Student: " + savedStudent.getFirstname() + " " + savedStudent.getLastname() + 
                               ", Email: " + savedStudent.getEmail() + 
                               ", ID: " + savedStudent.getStudentNumber();
            aiSearchService.indexEntity(savedStudent.getId().toString(), description);
        } catch (Exception e) {
            log.error("Failed to index student for AI search", e);
        }
        
        return savedStudent;
    }

    @Override
    public AdmissionStudent update(CreateStudentCommand updateStudentCommand) {
        validate(updateStudentCommand);

        val studentExists = admissionStudentRepository.existsByEmailOrNationalId(updateStudentCommand.getEmail(), updateStudentCommand.getNationalId());

        if(studentExists){
            throw new InvalidRequestException("Another Student with same details already exists");
        }

        val student = findById(updateStudentCommand.getId());

        student.update(updateStudentCommand);

        return student;
    }

    @Override
    protected Class<AdmissionStudent> getEntityClass() {
        return null;
    }

    @Override
    public Page<AdmissionStudent> findByApplicationStatus(com.edupack.admission.Models.Enums.ApplictionProgress status,
                                                         Pageable pageable, String search) {
        if (status == null) {
            return admissionStudentRepository.findAll(pageable);
        }
        String query = search == null ? "" : search.trim();
        if (query.isEmpty()) {
            return admissionStudentRepository.findByApplicationStatus(status, pageable);
        }
        return admissionStudentRepository.searchByApplicationStatus(status, query, pageable);
    }
}
 