package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.Models.StudentDiscount;
import com.edupack.feesmanagement.Repositories.DiscountRepository;
import com.edupack.feesmanagement.Repositories.StudentDiscountRepository;
import com.edupack.feesmanagement.services.StudentDiscountService;
import com.edupack.feesmanagement.services.commands.FeeFeatureCommands;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentDiscountServiceImpl implements StudentDiscountService {
    private static final Set<String> STATUSES = Set.of("PENDING", "APPROVED", "REJECTED", "CANCELLED");

    private final StudentDiscountRepository repository;
    private final AdmissionStudentRepository studentRepository;
    private final DiscountRepository discountRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StudentDiscount> findAll() {
        return repository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDiscount> findByStudent(Long studentId) {
        return repository.findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(studentId);
    }

    @Override
    @Transactional
    public StudentDiscount create(FeeFeatureCommands.CreateStudentDiscount command) {
        if (command == null || command.getStudentId() == null) throw new InvalidRequestException("Student is required");
        if (command.getDiscountId() == null) throw new InvalidRequestException("Discount is required");
        var student = studentRepository.findById(command.getStudentId())
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Student not found: " + command.getStudentId()));
        Discount discount = discountRepository.findById(command.getDiscountId())
                .filter(d -> !d.isDeleted() && d.isActive())
                .orElseThrow(() -> new InvalidRequestException("Active discount not found: " + command.getDiscountId()));
        if (command.getAcademicYearId() != null && !academicYearRepository.findById(command.getAcademicYearId()).isPresent()) {
            throw new InvalidRequestException("Academic year not found: " + command.getAcademicYearId());
        }
        if (command.getAcademicYearId() != null && repository.existsByStudent_IdAndDiscount_IdAndAcademicYear_IdAndDeletedFalse(
                student.getId(), discount.getId(), command.getAcademicYearId())) {
            throw new InvalidRequestException("This discount is already assigned to the student for the selected academic year");
        }
        StudentDiscount assignment = new StudentDiscount();
        assignment.setStudent(student);
        assignment.setDiscount(discount);
        if (command.getAcademicYearId() != null) {
            assignment.setAcademicYear(academicYearRepository.findById(command.getAcademicYearId()).orElse(null));
        }
        assignment.setReason(command.getReason());
        assignment.setStatus("PENDING");
        assignment.setAppliedAt(LocalDateTime.now());
        assignment.setDeleted(false);
        assignment.setActive(true);
        return repository.save(assignment);
    }

    @Override
    @Transactional
    public StudentDiscount setStatus(Long id, String status, String username) {
        StudentDiscount assignment = repository.findById(id)
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Student discount not found: " + id));
        String next = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(next)) throw new InvalidRequestException("Unknown student discount status: " + status);
        assignment.setStatus(next);
        if ("APPROVED".equals(next) || "REJECTED".equals(next)) {
            User user = username == null ? null : userRepository.findByUsername(username).orElse(null);
            assignment.setApprovedBy(user);
            assignment.setApprovedAt(LocalDateTime.now());
        }
        return repository.save(assignment);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        StudentDiscount assignment = repository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Student discount not found: " + id));
        assignment.setDeleted(true);
        assignment.setActive(false);
        repository.save(assignment);
    }
}
