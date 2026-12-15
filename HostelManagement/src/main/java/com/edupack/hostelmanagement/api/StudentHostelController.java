package com.edupack.hostelmanagement.api;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.AccessDeniedException;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.Repositories.HostelDetailRepository;
import com.edupack.hostelmanagement.Repositories.HostelHistoryRepository;
import com.edupack.hostelmanagement.Repositories.HostelRequestRepository;
import com.edupack.hostelmanagement.Repositories.HostelRoomCategoryRepository;
import com.edupack.hostelmanagement.services.HostelRequestService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Student-facing hostel endpoints. They resolve the signed-in student from the
 * security principal so a student can only ever read or create their own
 * requests and history.
 */
@RestController
@Tag(name = "Student Hostel Portal")
@RequestMapping("/v1/hostel/student")
public class StudentHostelController {

    private final AdmissionStudentRepository admissionStudentRepository;
    private final HostelDetailRepository hostelDetailRepository;
    private final HostelRoomCategoryRepository hostelRoomCategoryRepository;
    private final HostelRequestRepository hostelRequestRepository;
    private final HostelHistoryRepository hostelHistoryRepository;
    private final HostelRequestService hostelRequestService;

    public StudentHostelController(AdmissionStudentRepository admissionStudentRepository,
                                   HostelDetailRepository hostelDetailRepository,
                                   HostelRoomCategoryRepository hostelRoomCategoryRepository,
                                   HostelRequestRepository hostelRequestRepository,
                                   HostelHistoryRepository hostelHistoryRepository,
                                   HostelRequestService hostelRequestService) {
        this.admissionStudentRepository = admissionStudentRepository;
        this.hostelDetailRepository = hostelDetailRepository;
        this.hostelRoomCategoryRepository = hostelRoomCategoryRepository;
        this.hostelRequestRepository = hostelRequestRepository;
        this.hostelHistoryRepository = hostelHistoryRepository;
        this.hostelRequestService = hostelRequestService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get the signed-in student's hostel application data")
    public Map<String, Object> me(Principal principal) {
        AdmissionStudent student = currentStudent(principal);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("student", student);
        payload.put("requests", hostelRequestRepository
                .findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(student.getId()));
        payload.put("history", hostelHistoryRepository
                .findByStudent_IdAndDeletedFalseOrderByCheckInDateDesc(student.getId()));
        payload.put("hostels", hostelDetailRepository.findByDeletedFalseOrderByNameAsc());
        payload.put("categories", hostelRoomCategoryRepository.findByDeletedFalseOrderByCategoryAsc());
        return payload;
    }

    @GetMapping("/hostels")
    @Operation(summary = "Get hostel options for a student application")
    public List<?> hostels() {
        return hostelDetailRepository.findByDeletedFalseOrderByNameAsc();
    }

    @GetMapping("/my-requests")
    @Operation(summary = "Get the signed-in student's hostel requests")
    public List<HostelRequest> myRequests(Principal principal) {
        AdmissionStudent student = currentStudent(principal);
        return hostelRequestRepository
                .findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(student.getId());
    }

    @PostMapping("/apply")
    @Operation(summary = "Apply for hostel accommodation as the signed-in student")
    public HostelRequest apply(@RequestBody CreateHostelRequest request, Principal principal) {
        AdmissionStudent student = currentStudent(principal);
        request.setStudent(student.getId());
        return hostelRequestService.create(request);
    }

    private AdmissionStudent currentStudent(Principal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Only signed-in students can apply for hostel accommodation");
        }
        return admissionStudentRepository.findByLogin(principal.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "No student record is linked to the signed-in account"));
    }
}
