package com.edupack.financialcore.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.AccountingCategory;
import com.edupack.financialcore.Model.AccountingCategoryClass;
import com.edupack.financialcore.Model.AccountingCategorySubClass;
import com.edupack.financialcore.Repositories.AccountingCategoryClassRepository;
import com.edupack.financialcore.Repositories.AccountingCategoryRepository;
import com.edupack.financialcore.Repositories.AccountingCategorySubClassRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@Tag(name = "Finance Account Categories")
@RequestMapping("/v1/finance/accounting")
@RequiredArgsConstructor
public class AccountingCategoryController {

    private static final Set<String> CLASS_TYPES = Set.of("BALANCE_SHEET", "INCOME_STATEMENT");

    private final AccountingCategoryClassRepository classRepository;
    private final AccountingCategorySubClassRepository subClassRepository;
    private final AccountingCategoryRepository categoryRepository;

    // ---- classes -----------------------------------------------------------

    @GetMapping("/classes")
    @Operation(summary = "List financial category classes")
    public List<AccountingCategoryClass> listClasses() {
        return classRepository.findByDeletedFalseOrderByReportingOrderAscNameAsc();
    }

    @PostMapping("/classes")
    public ResponseEntity<AccountingCategoryClass> createClass(@RequestBody AccountingCategoryClass input) {
        if (input == null) {
            throw new InvalidRequestException("Category class payload is required");
        }
        if (!StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Class name is required");
        }
        input.setName(input.getName().trim());
        if (StringUtils.hasText(input.getType())) {
            String type = input.getType().trim().toUpperCase(Locale.ROOT).replace(' ', '_');
            if (!CLASS_TYPES.contains(type)) {
                throw new InvalidRequestException("Class type must be BALANCE_SHEET or INCOME_STATEMENT");
            }
            input.setType(type);
        }
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(classRepository.save(input));
    }

    @PutMapping("/classes/{id}")
    public AccountingCategoryClass updateClass(@PathVariable Long id,
                                               @RequestBody AccountingCategoryClass input) {
        AccountingCategoryClass existing = requireClass(id);
        if (input == null || !StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Class name is required");
        }
        existing.setName(input.getName().trim());
        existing.setReportingOrder(input.getReportingOrder());
        existing.setDebit(input.isDebit());
        existing.setSystem(input.isSystem());
        if (StringUtils.hasText(input.getType())) {
            String type = input.getType().trim().toUpperCase(Locale.ROOT).replace(' ', '_');
            if (!CLASS_TYPES.contains(type)) {
                throw new InvalidRequestException("Class type must be BALANCE_SHEET or INCOME_STATEMENT");
            }
            existing.setType(type);
        }
        return classRepository.save(existing);
    }

    @DeleteMapping("/classes/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        AccountingCategoryClass existing = requireClass(id);
        existing.setDeleted(true);
        existing.setActive(false);
        classRepository.save(existing);
        return ResponseEntity.noContent().build();
    }

    // ---- sub-classes -------------------------------------------------------

    @GetMapping("/sub-classes")
    @Operation(summary = "List financial category sub-classes")
    public List<AccountingCategorySubClass> listSubClasses(
            @RequestParam(required = false) Long categoryClassId) {
        if (categoryClassId != null) {
            return subClassRepository.findByCategoryClassIdAndDeletedFalseOrderByNameAsc(categoryClassId);
        }
        return subClassRepository.findByDeletedFalseOrderByCategoryClassIdAscNameAsc();
    }

    @PostMapping("/sub-classes")
    public ResponseEntity<AccountingCategorySubClass> createSubClass(
            @RequestBody AccountingCategorySubClass input) {
        if (input == null) {
            throw new InvalidRequestException("Sub-class payload is required");
        }
        if (!StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Sub-class name is required");
        }
        if (input.getCategoryClassId() == null) {
            throw new InvalidRequestException("Category class is required");
        }
        requireClass(input.getCategoryClassId());
        input.setId(null);
        input.setName(input.getName().trim());
        input.setActive(true);
        input.setDeleted(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(subClassRepository.save(input));
    }

    @PutMapping("/sub-classes/{id}")
    public AccountingCategorySubClass updateSubClass(@PathVariable Long id,
                                                     @RequestBody AccountingCategorySubClass input) {
        AccountingCategorySubClass existing = requireSubClass(id);
        if (input == null || !StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Sub-class name is required");
        }
        if (input.getCategoryClassId() != null) {
            requireClass(input.getCategoryClassId());
            existing.setCategoryClassId(input.getCategoryClassId());
        }
        existing.setName(input.getName().trim());
        return subClassRepository.save(existing);
    }

    @DeleteMapping("/sub-classes/{id}")
    public ResponseEntity<Void> deleteSubClass(@PathVariable Long id) {
        AccountingCategorySubClass existing = requireSubClass(id);
        existing.setDeleted(true);
        existing.setActive(false);
        subClassRepository.save(existing);
        return ResponseEntity.noContent().build();
    }

    // ---- categories --------------------------------------------------------

    @GetMapping("/categories")
    @Operation(summary = "List financial account categories")
    public List<AccountingCategory> listCategories(
            @RequestParam(required = false) Long categorySubClassId) {
        if (categorySubClassId != null) {
            return categoryRepository.findByCategorySubClassIdAndDeletedFalseOrderByNameAsc(categorySubClassId);
        }
        return categoryRepository.findByDeletedFalseOrderByCategorySubClassIdAscNameAsc();
    }

    @PostMapping("/categories")
    public ResponseEntity<AccountingCategory> createCategory(@RequestBody AccountingCategory input) {
        if (input == null) {
            throw new InvalidRequestException("Category payload is required");
        }
        if (!StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Category name is required");
        }
        if (input.getCategorySubClassId() == null) {
            throw new InvalidRequestException("Category sub-class is required");
        }
        requireSubClass(input.getCategorySubClassId());
        input.setId(null);
        input.setName(input.getName().trim());
        input.setActive(true);
        input.setDeleted(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryRepository.save(input));
    }

    @PutMapping("/categories/{id}")
    public AccountingCategory updateCategory(@PathVariable Long id, @RequestBody AccountingCategory input) {
        AccountingCategory existing = requireCategory(id);
        if (input == null || !StringUtils.hasText(input.getName())) {
            throw new InvalidRequestException("Category name is required");
        }
        if (input.getCategorySubClassId() != null) {
            requireSubClass(input.getCategorySubClassId());
            existing.setCategorySubClassId(input.getCategorySubClassId());
        }
        existing.setName(input.getName().trim());
        existing.setReportingOrder(input.getReportingOrder());
        return categoryRepository.save(existing);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        AccountingCategory existing = requireCategory(id);
        existing.setDeleted(true);
        existing.setActive(false);
        categoryRepository.save(existing);
        return ResponseEntity.noContent().build();
    }

    private AccountingCategoryClass requireClass(Long id) {
        return classRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Category class not found: " + id));
    }

    private AccountingCategorySubClass requireSubClass(Long id) {
        return subClassRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Category sub-class not found: " + id));
    }

    private AccountingCategory requireCategory(Long id) {
        return categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Category not found: " + id));
    }
}
