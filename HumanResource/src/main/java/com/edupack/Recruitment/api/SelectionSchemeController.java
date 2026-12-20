package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.SelectionScheme;
import com.edupack.Recruitment.context.services.SelectionSchemeService;
import com.edupack.Recruitment.context.services.commands.SaveSelectionSchemeCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Human Resource Recruitment - Selection Schemes")
@RequestMapping("/v1/hr/recruitment/selection-schemes")
@RequiredArgsConstructor
public class SelectionSchemeController {

    private final SelectionSchemeService selectionSchemeService;

    @GetMapping("/all")
    @Operation(summary = "List all selection schemes")
    public List<SelectionScheme> list() {
        return selectionSchemeService.findAll();
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page selection schemes")
    public Page<SelectionScheme> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "name,asc") String sort) {
        String[] parts = sort.split(",");
        Sort.Direction direction = parts.length > 1
                ? Sort.Direction.fromString(parts[1]) : Sort.Direction.ASC;
        String property = parts.length > 0 && !parts[0].isBlank() ? parts[0] : "name";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return selectionSchemeService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public SelectionScheme get(@PathVariable Long id) {
        return selectionSchemeService.findById(id);
    }

    @PostMapping("/create")
    @Operation(summary = "Create a selection scheme")
    public ResponseEntity<SelectionScheme> create(@RequestBody SaveSelectionSchemeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(selectionSchemeService.create(command));
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update a selection scheme")
    public SelectionScheme update(@PathVariable Long id, @RequestBody SaveSelectionSchemeCommand command) {
        return selectionSchemeService.update(id, command);
    }

    @GetMapping("/activate/{id}/{status}")
    @Operation(summary = "Activate or deactivate a selection scheme")
    public SelectionScheme activate(@PathVariable Long id, @PathVariable boolean status) {
        return selectionSchemeService.setActive(id, status);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Soft delete a selection scheme")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        selectionSchemeService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
