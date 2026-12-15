package com.edupack.parameters.institute.api;

import com.edupack.parameters.institute.context.CreateInstituteValueCommand;
import com.edupack.parameters.institute.context.InstituteValue;
import com.edupack.parameters.institute.context.InstituteValueService;
import com.edupack.parameters.institute.context.UpdateInstituteValueCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@Tag(name = "Institute Values")
@RequestMapping("/v1/institute/values")
public class InstituteValueController {

    private final InstituteValueService instituteValueService;

    public InstituteValueController(InstituteValueService instituteValueService) {
        this.instituteValueService = instituteValueService;
    }

    @Operation(summary = "Get all institute values")
    @GetMapping("/all")
    public Collection<InstituteValue> getAll() {
        return instituteValueService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Get paginated institute values")
    @GetMapping("/active-pageable")
    public Page<InstituteValue> getPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort.Direction direction = sort.length > 1
                ? Sort.Direction.fromString(sort[1])
                : Sort.Direction.ASC;
        String property = sort.length > 0 ? sort[0] : "id";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return instituteValueService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Get an institute value")
    @GetMapping("/{id}")
    public InstituteValue getById(@PathVariable Long id) {
        return instituteValueService.findById(id);
    }

    @Operation(summary = "Create an institute value")
    @PostMapping
    public ResponseEntity<InstituteValue> create(@Valid @RequestBody CreateInstituteValueCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(instituteValueService.create(command));
    }

    @Operation(summary = "Update an institute value")
    @PutMapping("/{id}")
    public InstituteValue update(@PathVariable Long id,
                                 @Valid @RequestBody UpdateInstituteValueCommand command) {
        command.setId(id);
        return instituteValueService.update(command);
    }

    @Operation(summary = "Delete an institute value")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        instituteValueService.pseudoDelete(id);
        return ResponseEntity.noContent().build();
    }
}
