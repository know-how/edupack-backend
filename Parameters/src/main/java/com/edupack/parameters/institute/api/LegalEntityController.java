package com.edupack.parameters.institute.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.parameters.institute.context.CreateLegalEntityCommand;
import com.edupack.parameters.institute.context.LegalEntity;
import com.edupack.parameters.institute.context.LegalEntityService;
import com.edupack.parameters.institute.context.UpdateLegalEntityCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@Tag(name = "Institute Legal Entities")
@RequestMapping("/v1/institute/legal-entities")
public class LegalEntityController {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "doc", "docx", "jpg", "jpeg", "png");

    private final LegalEntityService legalEntityService;

    @Value("${upload.directory}")
    private String uploadDir;

    public LegalEntityController(LegalEntityService legalEntityService) {
        this.legalEntityService = legalEntityService;
    }

    @Operation(summary = "Get all legal entities")
    @GetMapping("/all")
    public Collection<LegalEntity> getAll() {
        return legalEntityService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Get paginated legal entities")
    @GetMapping("/active-pageable")
    public Page<LegalEntity> getPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort.Direction direction = sort.length > 1
                ? Sort.Direction.fromString(sort[1])
                : Sort.Direction.ASC;
        String property = sort.length > 0 ? sort[0] : "id";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return legalEntityService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Get a legal entity")
    @GetMapping("/{id}")
    public LegalEntity getById(@PathVariable Long id) {
        return legalEntityService.findById(id);
    }

    @Operation(summary = "Create a legal entity")
    @PostMapping
    public ResponseEntity<LegalEntity> create(@Valid @RequestBody CreateLegalEntityCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(legalEntityService.create(command));
    }

    @Operation(summary = "Update a legal entity")
    @PutMapping("/{id}")
    public LegalEntity update(@PathVariable Long id,
                              @Valid @RequestBody UpdateLegalEntityCommand command) {
        command.setId(id);
        return legalEntityService.update(command);
    }

    @Operation(summary = "Delete a legal entity")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        legalEntityService.pseudoDelete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Attach or replace the legal document")
    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LegalEntity uploadDocument(@PathVariable Long id,
                                      @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Please choose a document to upload");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "document" : file.getOriginalFilename());
        if (originalName.contains("..")) {
            throw new InvalidRequestException("Invalid file name");
        }

        String extension = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) {
            extension = originalName.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidRequestException(
                    "Unsupported document type. Use PDF, Word or image files.");
        }

        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Path directory = Paths.get(uploadDir, "legal-entities").toAbsolutePath().normalize();
            Files.createDirectories(directory);
            Path target = directory.resolve(storedName).normalize();
            if (!target.startsWith(directory)) {
                throw new InvalidRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String documentUrl = "/v1/system-files/" + storedName + "/legal-entities";
            return legalEntityService.attachDocument(id, originalName, storedName, documentUrl);
        } catch (IOException ex) {
            throw new InvalidRequestException("Could not store the legal document");
        }
    }
}
