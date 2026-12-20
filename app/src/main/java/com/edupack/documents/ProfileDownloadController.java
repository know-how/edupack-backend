package com.edupack.documents;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "Profile Downloads")
@RequestMapping("/v1/documents")
@RequiredArgsConstructor
public class ProfileDownloadController {

    private final SimplePdfService pdfService;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final AdmissionStudentRepository studentRepository;

    @GetMapping("/employee-profile/{employeeId}")
    @Operation(summary = "Download an employee profile as PDF")
    public ResponseEntity<byte[]> downloadEmployeeProfile(@PathVariable Long employeeId) {
        HumanResourceEmployee e = employeeRepository.findById(employeeId)
                .filter(emp -> !emp.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Employee not found: " + employeeId));
        List<String> lines = new ArrayList<>();
        String fullName = ((e.getTitle() == null ? "" : e.getTitle() + " ") + (e.getFirstname() == null ? "" : e.getFirstname())
                + " " + (e.getLastname() == null ? "" : e.getLastname())).trim();
        add(lines, "Full Name", fullName);
        add(lines, "Employee Number", e.getEcnumber());
        add(lines, "Email", e.getEmail());
        add(lines, "Phone", e.getPhoneNumber());
        add(lines, "National ID", e.getNationalId());
        add(lines, "Gender", e.getGender() == null ? null : e.getGender().name());
        add(lines, "Date of Birth", e.getDateOfBirth() == null ? null : e.getDateOfBirth().toString());
        add(lines, "Joining Date", e.getJoiningDate() == null ? null : e.getJoiningDate().toString());
        add(lines, "Department", e.getDepartment() == null ? null : e.getDepartment().getName());
        add(lines, "Sub Department", e.getSubDepartment() == null ? null : e.getSubDepartment().getName());
        add(lines, "Section", e.getSection() == null ? null : e.getSection().getName());
        add(lines, "Position", e.getPosition() == null ? null : e.getPosition().getTitle());
        add(lines, "Employment Status", e.getEmploymentStatus() == null ? null : e.getEmploymentStatus().name());
        add(lines, "Employment Type", e.getType() == null ? null : e.getType().name());
        add(lines, "Nationality", e.getNationality());
        add(lines, "Marital Status", e.getMaritalStatus() == null ? null : e.getMaritalStatus().name());
        add(lines, "Address", e.getAddress());
        add(lines, "Driver Licence", e.getDriverLicenseNumber());
        add(lines, "", "");
        add(lines, "Generated", "Edupack Employee Profile PDF");
        return pdf("employee-profile-" + employeeId + ".pdf", "Employee Profile", lines);
    }

    @GetMapping("/student-profile/{studentId}")
    @Operation(summary = "Download a student profile as PDF")
    public ResponseEntity<byte[]> downloadStudentProfile(@PathVariable Long studentId) {
        AdmissionStudent s = studentRepository.findById(studentId)
                .filter(st -> !st.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Student not found: " + studentId));
        List<String> lines = new ArrayList<>();
        add(lines, "Full Name", ((s.getFirstname() == null ? "" : s.getFirstname()) + " " + (s.getLastname() == null ? "" : s.getLastname())).trim());
        add(lines, "Student Number", s.getStudentNumber());
        add(lines, "Application Code", s.getApplicationCode());
        add(lines, "Email", s.getEmail());
        add(lines, "Phone", s.getContact());
        add(lines, "Alternative Phone", s.getAltcontact());
        add(lines, "National ID", s.getNationalId());
        add(lines, "Gender", s.getGender() == null ? null : s.getGender().name());
        add(lines, "Nationality", s.getNationality());
        add(lines, "Application Status", s.getApplicationStatus() == null ? null : s.getApplicationStatus().name());
        add(lines, "Pipeline Status", s.getPipelineStatus());
        add(lines, "Programme", s.getProgram() == null || s.getProgram().getProgram() == null
                ? null : s.getProgram().getProgram().getName());
        add(lines, "Application Date", s.getApplicationDate() == null ? null : s.getApplicationDate().toString());
        add(lines, "Address", s.getPhysicalAddress());
        add(lines, "", "");
        add(lines, "Generated", "Edupack Student Profile PDF");
        return pdf("student-profile-" + studentId + ".pdf", "Student Profile", lines);
    }

    private void add(List<String> lines, String label, String value) {
        if (label == null || label.isEmpty()) { lines.add(""); return; }
        lines.add(label + ": " + (value == null || value.isBlank() ? "-" : value));
    }

    private ResponseEntity<byte[]> pdf(String fileName, String title, List<String> lines) {
        byte[] bytes = pdfService.build(title, lines);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(bytes);
    }
}
