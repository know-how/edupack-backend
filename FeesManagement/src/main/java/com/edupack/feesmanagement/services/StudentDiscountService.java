package com.edupack.feesmanagement.services;

import com.edupack.feesmanagement.Models.StudentDiscount;
import com.edupack.feesmanagement.services.commands.FeeFeatureCommands;

import java.util.List;

public interface StudentDiscountService {
    List<StudentDiscount> findAll();
    List<StudentDiscount> findByStudent(Long studentId);
    StudentDiscount create(FeeFeatureCommands.CreateStudentDiscount command);
    StudentDiscount setStatus(Long id, String status, String username);
    void delete(Long id);
}
