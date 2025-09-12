package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDocument;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Hr.context.services.commands.CreateDocument;
import com.edupack.Hr.context.services.HumanResourceEmployeeDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Tag(name = "Human Resource Employee Documents Details")
@RequestMapping("/v1/hr/employee")
public class EmployeeDocumentController {
    private final HumanResourceEmployeeDocumentService humanResourceEmployeeDocumentService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public EmployeeDocumentController(HumanResourceEmployeeDocumentService humanResourceEmployeeDocumentService, HumanResourceEmployeeService humanResourceEmployeeService) {
        this.humanResourceEmployeeDocumentService = humanResourceEmployeeDocumentService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @PostMapping("/employee-document/create")
    @Operation(summary = "Create Employee Document Details")
    public HumanResourceEmployeeDocument createEmployeeDocument(@RequestBody CreateDocument createDocument) {
        return humanResourceEmployeeDocumentService.create(createDocument);
    }

    @PutMapping("/update-employee-document/{documentId}")
    @Operation(summary = "Update Employee Document Details")
    public HumanResourceEmployeeDocument updateDocument(@RequestBody CreateDocument updateDocumentContext, @PathVariable long documentId) {
        updateDocumentContext.setId(documentId);
        return humanResourceEmployeeDocumentService.update(updateDocumentContext);
    }

    @GetMapping("/all-employee-documents/{employeeId}")
    @Operation(summary = "Get All Employees Documents Details")
    public Collection<HumanResourceEmployeeDocument> getAllEmployeesDocuments(@PathVariable Long employeeId) {
        HumanResourceEmployee employee = humanResourceEmployeeService.findById(employeeId);
        return humanResourceEmployeeDocumentService.findByEmployee(employee);
    }

//    @GetMapping("/all-employee-documents-pageable/{employeeId}")
//    @Operation(summary = "Get All Employee Documents Pageable")
//    public Page<HumanResourceEmployeeDocument> getAllEmployeesDocumentsPageable(
//            @PathVariable Long employeeId,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String searchQuery,
//            @RequestParam(defaultValue = "id,asc") String[] sort) {
//
//        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
//        if (sort.length > 2) {
//            for (int i = 2; i < sort.length; i += 2) {
//                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
//            }
//        }
//        Pageable pageable = PageRequest.of(page, size, sorting);
//        return humanResourceEmployeeDocumentService.findAllAndDeletedIsFalse(employeeId, pageable, searchQuery);
//    }

    @DeleteMapping("/delete-employee-document/{documentId}")
    @Operation(summary = "Permanently Delete Employee Document")
    public void delete(@PathVariable long documentId) {
        humanResourceEmployeeDocumentService.delete(documentId);
    }

    @DeleteMapping("/soft-delete-employee-document/{documentId}")
    @Operation(summary = "Soft Delete Employee Document")
    public void softDelete(@PathVariable long documentId) {
        humanResourceEmployeeDocumentService.pseudoDelete(documentId);
    }
}