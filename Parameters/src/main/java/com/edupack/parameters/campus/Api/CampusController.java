package com.edupack.parameters.campus.Api; // Package Api

import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.services.CampusService;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parameters/campuses")
@RequiredArgsConstructor
public class CampusController {

    private final CampusService campusService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<Campus>> getAllCampuses() {
        return ResponseEntity.ok(campusService.findAll());
    }

    @GetMapping("/pageable")
    public Page<Campus> getPageableCampuses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return campusService.findAll(pageable, searchQuery);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Campus> getCampus(@PathVariable Long id) {
        return ResponseEntity.ok(campusService.findById(id));
    }

    @PostMapping({"/", ""})
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<Campus> createCampus(@RequestBody CreateCampusCommand command) {
        return ResponseEntity.ok(campusService.create(command));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<Campus> updateCampus(@PathVariable Long id, @RequestBody CreateCampusCommand command) {
        return ResponseEntity.ok(campusService.update(id, command));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<Void> deleteCampus(@PathVariable Long id) {
        campusService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
