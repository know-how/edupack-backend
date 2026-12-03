package com.edupack.billing.services;

import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.services.commands.CreateStudentAccountCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentAccountService {

    StudentAccount create(CreateStudentAccountCommand command);

    StudentAccount update(Long id, CreateStudentAccountCommand command);

    StudentAccount findById(Long id);

    StudentAccount findByStudentId(Long studentId);

    Page<StudentAccount> findAll(Pageable pageable);

    void softDelete(Long id);
}
