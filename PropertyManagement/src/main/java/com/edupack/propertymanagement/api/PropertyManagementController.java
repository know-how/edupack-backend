package com.edupack.propertymanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.propertymanagement.Model.PropertyComponent;
import com.edupack.propertymanagement.Model.PropertyConnection;
import com.edupack.propertymanagement.Model.PropertyDependant;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Model.PropertyDisconnection;
import com.edupack.propertymanagement.Model.PropertyDocument;
import com.edupack.propertymanagement.Model.PropertyOwnership;
import com.edupack.propertymanagement.Model.PropertyServiceType;
import com.edupack.propertymanagement.services.PropertyManagementService;
import com.edupack.propertymanagement.services.commands.CommissionPropertyCommand;
import com.edupack.propertymanagement.services.commands.CreatePropertyCommand;
import com.edupack.propertymanagement.services.commands.DependantCommand;
import com.edupack.propertymanagement.services.commands.PropertyComponentCommand;
import com.edupack.propertymanagement.services.commands.DisconnectionCommand;
import com.edupack.propertymanagement.services.commands.DocumentCommand;
import com.edupack.propertymanagement.services.commands.OwnershipChangeCommand;
import com.edupack.propertymanagement.services.commands.ReconnectionCommand;
import com.edupack.propertymanagement.services.commands.UpdatePropertyCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@Tag(name = "Property Management")
@RequestMapping("/v1/property-management")
@RequiredArgsConstructor
public class PropertyManagementController {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "doc", "docx", "jpg", "jpeg", "png");

    private final PropertyManagementService propertyManagementService;

    @Value("${upload.directory}")
    private String uploadDir;

    public record ServiceTypeRequest(String name) {
    }

    @Operation(summary = "Get paginated properties")
    @GetMapping({"", "/"})
    public ResponseEntity<Page<PropertyDetail>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return ResponseEntity.ok(propertyManagementService.findAll(buildPageable(page, size, sort), searchQuery));
    }

    @Operation(summary = "Get a property")
    @GetMapping("/{id}")
    public ResponseEntity<PropertyDetail> findById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.findById(id));
    }

    @Operation(summary = "Create a property")
    @PostMapping({"", "/"})
    public ResponseEntity<PropertyDetail> create(@RequestBody CreatePropertyCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.create(command));
    }

    @Operation(summary = "Update a property")
    @PutMapping("/{id}")
    public ResponseEntity<PropertyDetail> update(@PathVariable Long id,
                                                  @RequestBody UpdatePropertyCommand command) {
        return ResponseEntity.ok(propertyManagementService.update(id, command));
    }

    @Operation(summary = "Soft delete a property")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        propertyManagementService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List fixed-asset components for a property")
    @GetMapping("/{id}/components")
    public ResponseEntity<List<PropertyComponent>> listComponents(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.listComponents(id));
    }

    @Operation(summary = "Add a component asset to a property (component accounting)")
    @PostMapping("/{id}/components")
    public ResponseEntity<PropertyComponent> addComponent(@PathVariable Long id,
                                                          @RequestBody PropertyComponentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.addComponent(id, command));
    }

    @Operation(summary = "Remove a property component and derecognise its asset")
    @DeleteMapping("/components/{componentId}")
    public ResponseEntity<Void> removeComponent(@PathVariable Long componentId) {
        propertyManagementService.removeComponent(componentId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Commission a property under construction (CIP -> building asset)")
    @PostMapping("/{id}/commission")
    public ResponseEntity<PropertyDetail> commission(@PathVariable Long id,
                                                     @RequestBody(required = false) CommissionPropertyCommand command) {
        return ResponseEntity.ok(propertyManagementService.commission(id, command));
    }

    @Operation(summary = "List property dependants")
    @GetMapping("/{id}/dependants")
    public ResponseEntity<List<PropertyDependant>> listDependants(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.listDependants(id));
    }

    @Operation(summary = "Add a property dependant")
    @PostMapping("/{id}/dependants")
    public ResponseEntity<PropertyDependant> addDependant(@PathVariable Long id,
                                                           @RequestBody DependantCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.addDependant(id, command));
    }

    @Operation(summary = "Remove a property dependant")
    @DeleteMapping("/dependants/{dependantId}")
    public ResponseEntity<Void> removeDependant(@PathVariable Long dependantId) {
        propertyManagementService.removeDependant(dependantId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List ownership changes for a property")
    @GetMapping("/{id}/ownership")
    public ResponseEntity<List<PropertyOwnership>> listOwnership(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.listOwnership(id));
    }

    @Operation(summary = "Record an ownership change")
    @PostMapping("/{id}/ownership")
    public ResponseEntity<PropertyOwnership> changeOwnership(@PathVariable Long id,
                                                              @RequestBody OwnershipChangeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.changeOwnership(id, command));
    }

    @Operation(summary = "List disconnections for a property")
    @GetMapping("/{id}/disconnections")
    public ResponseEntity<List<PropertyDisconnection>> listDisconnections(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.listDisconnections(id));
    }

    @Operation(summary = "Disconnect a property service")
    @PostMapping("/{id}/disconnections")
    public ResponseEntity<PropertyDisconnection> disconnect(@PathVariable Long id,
                                                             @RequestBody DisconnectionCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.disconnect(id, command));
    }

    @Operation(summary = "Reconnect a disconnected property service")
    @PostMapping("/disconnections/{disconnectionId}/reconnect")
    public ResponseEntity<PropertyConnection> reconnect(@PathVariable Long disconnectionId,
                                                         @RequestBody ReconnectionCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.reconnect(disconnectionId, command));
    }

    @Operation(summary = "List documents for a property")
    @GetMapping("/{id}/documents")
    public ResponseEntity<List<PropertyDocument>> listDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(propertyManagementService.listDocuments(id));
    }

    @Operation(summary = "Attach a document to a property")
    @PostMapping("/{id}/documents")
    public ResponseEntity<PropertyDocument> addDocument(@PathVariable Long id,
                                                         @RequestBody DocumentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.addDocument(id, command));
    }

    @Operation(summary = "Upload a document for a property")
    @PostMapping(value = "/{id}/documents/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PropertyDocument> uploadDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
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
        String documentUrl = "/v1/system-files/" + storedName + "/property-documents";
        try {
            Path directory = Paths.get(uploadDir, "property-documents").toAbsolutePath().normalize();
            Files.createDirectories(directory);
            Path target = directory.resolve(storedName).normalize();
            if (!target.startsWith(directory)) {
                throw new InvalidRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new InvalidRequestException("Could not store the property document");
        }

        PropertyDocument document = propertyManagementService.addDocument(
                id, new DocumentCommand(originalName, description, documentUrl));
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @Operation(summary = "Soft delete a property document")
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> removeDocument(@PathVariable Long documentId) {
        propertyManagementService.removeDocument(documentId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List property service types")
    @GetMapping("/service-types")
    public ResponseEntity<List<PropertyServiceType>> listServiceTypes() {
        return ResponseEntity.ok(propertyManagementService.listServiceTypes());
    }

    @Operation(summary = "Create a property service type")
    @PostMapping("/service-types")
    public ResponseEntity<PropertyServiceType> createServiceType(
            @RequestBody ServiceTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(propertyManagementService.createServiceType(request == null ? null : request.name()));
    }

    @Operation(summary = "Property management dashboard counts")
    @GetMapping("/dashboard")
    public ResponseEntity<PropertyManagementService.DashboardStats> dashboard() {
        return ResponseEntity.ok(propertyManagementService.dashboard());
    }

    private Pageable buildPageable(int page, int size, String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.ASC, "id");
        if (sort != null && sort.length > 0) {
            List<Sort.Order> orders = new ArrayList<>();
            if (sort.length == 1) {
                orders.add(new Sort.Order(Sort.Direction.ASC, sort[0]));
            } else {
                for (int i = 0; i + 1 < sort.length; i += 2) {
                    orders.add(new Sort.Order(Sort.Direction.fromString(sort[i + 1]), sort[i]));
                }
            }
            if (!orders.isEmpty()) {
                sorting = Sort.by(orders);
            }
        }
        return PageRequest.of(page, size, sorting);
    }
}
