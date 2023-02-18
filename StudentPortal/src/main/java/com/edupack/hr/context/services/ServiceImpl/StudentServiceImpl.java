package com.edupack.hr.context.services.ServiceImpl;

import com.edupack.hr.context.services.StudentService;
import com.edupack.admission.services.serviceImpl.AdmissionStudentServiceImpl;
import com.edupack.studentcontex.Repositories.StudentRepository;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.ServiceImpl
 * @Date 12/11/2022
 */
@Service
public class StudentServiceImpl extends AdmissionStudentServiceImpl implements StudentService {
    /* Created by knowhow on 12/11/2022 */

    private final StudentRepository studentRepository;
//    private final FeesManagementRepository feesManagementRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        super(studentRepository);
        this.studentRepository = studentRepository;
    }
}
 