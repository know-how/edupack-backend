package com.edupack.hr.ApiControllers;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.models.HumanResourceEmployeeBank;
import com.edupack.hr.context.models.HumanResourceEmployeeDocument;
import com.edupack.hr.context.services.Create.CreateDocument;
import com.edupack.hr.context.services.Create.CreateEmployeeBankDetailes;
import com.edupack.hr.context.services.HumanResourceEmployeeDocumentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Api(tags = "Human Resource employee documents details")
@RequestMapping("/v1/hr/employee")
public class EmployeeDocumentController {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeDocumentService humanResourceEmployeeDocumentService;

    public EmployeeDocumentController(HumanResourceEmployeeDocumentService humanResourceEmployeeDocumentService) {
        this.humanResourceEmployeeDocumentService = humanResourceEmployeeDocumentService;
    }

    @PostMapping("/employee-document/create")
    @ApiOperation("Create Employee document details")
    public HumanResourceEmployeeDocument createEmployeeDocument(@RequestBody CreateDocument createDocument) {
        return humanResourceEmployeeDocumentService.create(createDocument);
    }

    @PutMapping("/update-employee-document/{documentId}")
    @ApiOperation("Update Employee Bank details")
    public HumanResourceEmployeeDocument updateBank(@RequestBody CreateDocument updateDocumentContext, @PathVariable long documentId) {
        updateDocumentContext.setId(documentId);
        return humanResourceEmployeeDocumentService.update(updateDocumentContext);
    }

    @GetMapping("/all-employee-details/employee")
    @ApiOperation("Get all Employees documents details")
    public Collection<HumanResourceEmployeeDocument> getAllEmployeesDocuments (@PathVariable HumanResourceEmployee employee){
        return humanResourceEmployeeDocumentService.findByEmployee(employee);
    }

    @PostMapping("/delete-employee-document/{documentId}")
    @ApiOperation("Delete employee document")
    public HumanResourceEmployeeDocument delete(@PathVariable long documetId) {
        humanResourceEmployeeDocumentService.delete(documetId);
        return null;
    }
}
 