package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.admission.services.commands.CreateStudentCommand;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.usermanager.user.service.password.PasswordGenerator;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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
    private PasswordGenerator passwordGenerator;

    public AdmissionStudentServiceImpl(AdmissionStudentRepository admissionStudentRepository){
        super(admissionStudentRepository);
        this.admissionStudentRepository= admissionStudentRepository;

    }

    @Override
    public AdmissionStudent create(CreateStudentCommand createStudentCommand) {
        validate(createStudentCommand);

        if (admissionStudentRepository.existsByEmailOrNationalId(createStudentCommand.getEmail(),createStudentCommand.getNationalId())) {
            throw new InvalidRequestException("User with the same email, national id and lastname [" + createStudentCommand.getEmail() + createStudentCommand.getNationalId() + "] " +
                    "already exist");
        }

//        if (userDao.existsByEmail(createUserCommand.getEmail())) {
//            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
//                    "already exist");
//        }

//        val group = groupService.findById(createUserCommand.getGroupId());

        val student = AdmissionStudent.fromCommand(createStudentCommand);

        val password = passwordGenerator.generate();

//        user.setPassword(passwordEncoder.encode(password));

//        user.setGroup(group);

        val persistedStudent = admissionStudentRepository.save(student);
//
//        val newUserEvent = new NewUserEvent( persistedUser, password);
//
//        applicationEventPublisher.publishEvent(newUserEvent);

        return persistedStudent;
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
}
 