package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Repositories.AdmissionProgramRepository;
import com.edupack.admission.services.AdmissionProgramService;
import com.edupack.admission.services.commands.CreateAdmissionProgram;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/v1/admissions/setup/programs")
@RequiredArgsConstructor
public class AdmissionSetupProgramController {

    private final AdmissionProgramService programService;
    private final AdmissionProgramRepository programRepository;

    @GetMapping("/all")
    public Collection<AdmissionProgram> all() {
        return programService.findAllAndDeletedIsFalse();
    }

    @GetMapping
    public Page<AdmissionProgram> page(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return programRepository.search(query == null ? "" : query, pageable);
    }

    @PostMapping
    public AdmissionProgram create(@RequestBody CreateAdmissionProgram command) {
        return programService.create(command);
    }

    @PutMapping("/{id}")
    public AdmissionProgram update(@PathVariable long id, @RequestBody CreateAdmissionProgram command) {
        command.setId(id);
        return programService.update(command);
    }

    @PutMapping("/{id}/activate")
    public AdmissionProgram activate(@PathVariable long id, @RequestParam boolean status) {
        AdmissionProgram program = programRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Admission program " + id + " does not exist"));
        program.setActive(status);
        return programRepository.save(program);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        programService.delete(id);
    }
}
