package com.edupack.financialcore.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
@Tag(name = "Finance Cost Centres")
@RequestMapping("/v1/finance/cost-centers")
@RequiredArgsConstructor
public class CostCenterController {

    private final CostCenterRepository repository;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping
    @Operation(summary = "List cost centres")
    public List<CostCenter> list() {
        return repository.findByDeletedFalseOrderByCodeAsc();
    }

    @GetMapping("/{id}")
    public CostCenter get(@PathVariable Long id) {
        return require(id);
    }

    @PostMapping
    public ResponseEntity<CostCenter> create(@RequestBody CostCenter input) {
        if (input == null) {
            throw new InvalidRequestException("Cost centre payload is required");
        }
        validate(input, null);
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(input));
    }

    @PutMapping("/{id}")
    public CostCenter update(@PathVariable Long id, @RequestBody CostCenter input) {
        CostCenter existing = require(id);
        if (input == null) {
            throw new InvalidRequestException("Cost centre payload is required");
        }
        validate(input, id);
        existing.setCode(input.getCode());
        existing.setName(input.getName());
        existing.setDescription(input.getDescription());
        existing.setDepartmentId(input.getDepartmentId());
        existing.setSubDepartmentId(input.getSubDepartmentId());
        existing.setModuleRoute(input.getModuleRoute());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        CostCenter existing = require(id);
        existing.setDeleted(true);
        existing.setActive(false);
        repository.save(existing);
        return ResponseEntity.noContent().build();
    }

    private void validate(CostCenter center, Long currentId) {
        if (!StringUtils.hasText(center.getCode())) {
            throw new InvalidRequestException("Cost centre code is required");
        }
        if (!StringUtils.hasText(center.getName())) {
            throw new InvalidRequestException("Cost centre name is required");
        }
        if (center.getDepartmentId() == null) {
            throw new InvalidRequestException("Department is required for a cost centre");
        }
        Long departmentCount = jdbcTemplate.queryForObject(
                "select count(*) from public.human_resource_department where id = ? and coalesce(deleted, false) = false",
                Long.class, center.getDepartmentId());
        if (departmentCount == null || departmentCount == 0) {
            throw new RecordNotFoundException("Department not found: " + center.getDepartmentId());
        }
        if (center.getSubDepartmentId() != null) {
            List<Long> parentIds = jdbcTemplate.query(
                    "select department_id from public.human_resource_sub_department where id = ? and coalesce(deleted, false) = false",
                    (rs, rowNum) -> (Long) rs.getObject(1), center.getSubDepartmentId());
            if (parentIds.isEmpty()) {
                throw new RecordNotFoundException("Sub department not found: " + center.getSubDepartmentId());
            }
            Long parentDepartmentId = parentIds.get(0);
            if (parentDepartmentId == null || !parentDepartmentId.equals(center.getDepartmentId())) {
                throw new InvalidRequestException("Selected sub department does not belong to the selected department");
            }
        }
        center.setCode(center.getCode().trim().toUpperCase(Locale.ROOT));
        center.setName(center.getName().trim());
        center.setDescription(StringUtils.hasText(center.getDescription()) ? center.getDescription().trim() : null);
        center.setModuleRoute(StringUtils.hasText(center.getModuleRoute()) ? center.getModuleRoute().trim() : null);
        repository.findByCodeIgnoreCaseAndDeletedFalse(center.getCode())
                .filter(other -> currentId == null || !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new InvalidRequestException("Cost centre code " + center.getCode() + " already exists");
                });
    }

    private CostCenter require(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Cost centre not found: " + id));
    }
}
