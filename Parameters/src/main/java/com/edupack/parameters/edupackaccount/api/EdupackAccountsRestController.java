package com.edupack.parameters.edupackaccount.api;

import com.edupack.parameters.edupackaccount.context.CreateSchoolAccountCommand;
import com.edupack.parameters.edupackaccount.context.SchoolAccount;
import com.edupack.parameters.edupackaccount.context.SchoolAccountService;
import com.edupack.parameters.edupackaccount.context.UpdateSchoolAccountCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@Tag(name = "Edupack Accounts")
@RequestMapping("/v1/edupack-accounts")
public class EdupackAccountsRestController {

    private final SchoolAccountService schoolAccountService;

    public EdupackAccountsRestController(SchoolAccountService schoolAccountService) {
        this.schoolAccountService = schoolAccountService;
    }

    @Operation(summary = "Get All Edupack Accounts")
    @GetMapping("/all")
    public Collection<SchoolAccount> getAllEdupackAccounts() {
        return schoolAccountService.findAll();
    }

    @Operation(summary = "Get Paginated Edupack Accounts")
    @GetMapping
    public Page<SchoolAccount> getPaginatedEdupackAccounts(@PageableDefault(size = 20, sort = "accountName") Pageable pageable,
                                                           @RequestParam(value = "search", required = false) String search) {
        return schoolAccountService.findAll(pageable, search);
    }

    @Operation(summary = "Get Edupack Account")
    @GetMapping("/{edupackaAccountId}")
    public SchoolAccount getPaginatedEdupackAccounts(@PathVariable("edupackAccountId") Long edupackAccountId) {
        return schoolAccountService.findById(edupackAccountId);
    }

    @Operation(summary = "Create Edupack Account")
    @PostMapping
    public SchoolAccount create(@RequestBody CreateSchoolAccountCommand createSchoolAccountCommand) {
        return schoolAccountService.create(createSchoolAccountCommand);
    }

    @Operation(summary = "Update Edupack Account")
    @PutMapping("/{edupackAccountId}")
    public SchoolAccount update(@PathVariable("edupackAccountId") Long edupackAccountId,
                                @RequestBody UpdateSchoolAccountCommand updateEdupackAccountCommand) {
        updateEdupackAccountCommand.setId(edupackAccountId);
        return schoolAccountService.update(updateEdupackAccountCommand);
    }

    @Operation(summary = "Delete Edupack Account")
    @DeleteMapping("/{edupackAccountId}")
    public void delete(@PathVariable("edupackAccountId") Long edupackAccountId) {
        schoolAccountService.delete(edupackAccountId);
    }

}
