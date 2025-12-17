package com.edupack.parameters.campus.Api; // Package Api

import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.services.CampusService;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/parameters/campuses")
@RequiredArgsConstructor
public class CampusController {

    private final CampusService campusService;

    @GetMapping
    public ResponseEntity<List<Campus>> getAllCampuses() {
        return ResponseEntity.ok(campusService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public ResponseEntity<Campus> createCampus(@RequestBody CreateCampusCommand command) {
        return ResponseEntity.ok(campusService.create(command));
    }
}
