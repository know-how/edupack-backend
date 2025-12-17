package com.edupack.parameters.institute.api;

import com.edupack.parameters.institute.context.CreateInstituteCommand;
import com.edupack.parameters.institute.context.Institute;
import com.edupack.parameters.institute.context.InstituteService;
import com.edupack.parameters.institute.context.UpdateInstituteCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.parameters.institute.com.edupack.projects.api
 * @Date 9/11/2022
 */
@RestController
@Tag(name = "School Management")
@RequestMapping("/v1/institute-accounts")
public class InstituteController {
    /* Created by knowhow on 9/11/2022 */

    private final InstituteService instituteService;

    public InstituteController(InstituteService instituteService) {
        this.instituteService = instituteService;
    }

    @Operation(summary = "Get All Edupack Accounts")
    @GetMapping("/all")
    public Collection<Institute> getAllEdupackAccounts() {
        return instituteService.findAll();
    }

    @Operation(summary = "Get Paginated Edupack Accounts")
    @GetMapping
    public Page<Institute> getPaginatedEdupackAccounts(@PageableDefault(size = 20, sort = "accountName") Pageable pageable,
                                                           @RequestParam(value = "search", required = false) String search) {
        return instituteService.findAll(pageable, search);
    }

    @Operation(summary = "Get Institute Account")
    @GetMapping("/{edupackaAccountId}")
    public Institute getPaginatedEdupackAccounts(@PathVariable("edupackAccountId") Long edupackAccountId) {
        return instituteService.findById(edupackAccountId);
    }

    @Operation(summary = "Create Institute Account")
    @PostMapping
    public Institute create(@RequestBody CreateInstituteCommand createInstitute) {
        return instituteService.create(createInstitute);
    }

    @Operation(summary = "Update Institute Account")
    @PutMapping("/{instituteId}")
    public Institute update(@PathVariable("edupackAccountId") Long edupackAccountId,
                                @RequestBody UpdateInstituteCommand updateInstituteCommand) {
        updateInstituteCommand.setId(edupackAccountId);
        return instituteService.update(updateInstituteCommand);
    }

    @Operation(summary = "Delete Schoo Account")
    @DeleteMapping("/{instituteId}")
    public void delete(@PathVariable("instituteId") Long edupackAccountId) {
        instituteService.delete(edupackAccountId);
    }
}
 