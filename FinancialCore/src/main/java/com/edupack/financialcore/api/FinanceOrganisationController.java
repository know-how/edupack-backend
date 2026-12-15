package com.edupack.financialcore.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-only organisation lookup for finance screens (cost centres, budgets,
 * vote lines) so finance forms can offer department/sub-department selects
 * without depending on HR-specific UI services.
 */
@RestController
@Tag(name = "Finance Organisation")
@RequestMapping("/v1/finance/organisation")
@RequiredArgsConstructor
public class FinanceOrganisationController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/departments")
    @Operation(summary = "List departments for finance lookups")
    public List<Map<String, Object>> departments() {
        return jdbcTemplate.query("""
                select id, code, name, description
                from public.human_resource_department
                where coalesce(deleted, false) = false
                order by name
                """, (rs, rowNum) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("code", rs.getString("code"));
            row.put("name", rs.getString("name"));
            row.put("description", rs.getString("description"));
            return row;
        });
    }

    @GetMapping("/sub-departments")
    @Operation(summary = "List sub-departments for finance lookups")
    public List<Map<String, Object>> subDepartments() {
        return jdbcTemplate.query("""
                select id, code, name, department_id, description
                from public.human_resource_sub_department
                where coalesce(deleted, false) = false
                order by name
                """, (rs, rowNum) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("code", rs.getString("code"));
            row.put("name", rs.getString("name"));
            row.put("departmentId", rs.getObject("department_id"));
            row.put("description", rs.getString("description"));
            return row;
        });
    }

    @GetMapping("/sections")
    @Operation(summary = "List sections for finance lookups")
    public List<Map<String, Object>> sections() {
        return jdbcTemplate.query("""
                select id, code, name, sub_department_id, description
                from public.human_resource_section
                where coalesce(deleted, false) = false
                order by name
                """, (rs, rowNum) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getLong("id"));
            row.put("code", rs.getString("code"));
            row.put("name", rs.getString("name"));
            row.put("subDepartmentId", rs.getObject("sub_department_id"));
            row.put("description", rs.getString("description"));
            return row;
        });
    }
}
