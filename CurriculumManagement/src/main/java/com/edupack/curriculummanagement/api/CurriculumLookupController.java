package com.edupack.curriculummanagement.api;

import com.edupack.commons.lookup.LookupItem;
import com.edupack.commons.lookup.LookupPage;
import com.edupack.commons.lookup.LookupSupport;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Curriculum Lookups")
@RequestMapping("/api/v1/curriculum")
@RequiredArgsConstructor
public class CurriculumLookupController {
    private final CurriculumProgramRepository programRepository;

    @GetMapping("/programs/lookup")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for curriculum programmes")
    public LookupPage programs(@RequestParam(required = false) String search,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        List<LookupItem> items = programRepository.findAll().stream()
                .filter(p -> !p.isDeleted())
                .map(p -> {
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("duration", p.getDuration());
                    meta.put("studyMode", p.getStudyMode() == null ? null : p.getStudyMode().name());
                    return new LookupItem(p.getId(), p.getName() + " (" + p.getCode() + ")", p.getCode(), meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }
}
