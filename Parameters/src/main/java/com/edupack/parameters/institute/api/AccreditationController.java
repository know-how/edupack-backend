package com.edupack.parameters.institute.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.parameters.institute.context.Accreditation;
import com.edupack.parameters.institute.context.AccreditationService;
import com.edupack.parameters.institute.context.CreateAccreditationCommand;
import com.edupack.parameters.institute.context.UpdateAccreditationCommand;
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
@Tag(name = "Institute Accreditations")
@RequestMapping("/v1/institute/accreditations")
public class AccreditationController {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "doc", "docx", "jpg", "jpeg", "png");

    private final AccreditationService accreditationService;

    @Value("${upload.directory}")
    private String uploadDir;

    public AccreditationController(AccreditationService accreditationService) {
        this.accreditationService = accreditationService;
    }

    @Operation(summary = "Get all accreditations")
    @GetMapping("/all")
    public Collection<Accreditation> getAll() {
        return accreditationService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Get paginated accreditations")
    @GetMapping("/active-pageable")
    public Page<Accreditation> getPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort.Direction direction = sort.length > 1
                ? Sort.Direction.fromString(sort[1])
                : Sort.Direction.ASC;
        String property = sort.length > 0 ? sort[0] : "id";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return accreditationService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Get an accreditation")
    @GetMapping("/{id}")
    public Accreditation getById(@PathVariable Long id) {
        return accreditationService.findById(id);
    }

    @Operation(summary = "Create an accreditation")
    @PostMapping
    public ResponseEntity<Accreditation> create(@Valid @RequestBody CreateAccreditationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accreditationService.create(command));
    }

    @Operation(summary = "Update an accreditation")
    @PutMapping("/{id}")
    public Accreditation update(@PathVariable Long id,
                                @Valid @RequestBody UpdateAccreditationCommand command) {
        command.setId(id);
        return accreditationService.update(command);
    }

    @Operation(summary = "Delete an accreditation")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accreditationService.pseudoDelete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Attach or replace the accreditation document")
    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Accreditation uploadDocument(@PathVariable Long id,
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
            Path directory = Paths.get(uploadDir, "accreditations").toAbsolutePath().normalize();
            Files.createDirectories(directory);
            Path target = directory.resolve(storedName).normalize();
            if (!target.startsWith(directory)) {
                throw new InvalidRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String attachmentUrl = "/v1/system-files/" + storedName + "/accreditations";
            return accreditationService.attachDocument(id, originalName, storedName, attachmentUrl);
        } catch (IOException ex) {
            throw new InvalidRequestException("Could not store the accreditation document");
        }
    }
}
