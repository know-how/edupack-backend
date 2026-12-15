package com.edupack.filemovement.api;

import com.edupack.filemovement.Model.FileContent;
import com.edupack.filemovement.Model.FileDetail;
import com.edupack.filemovement.Model.FileHistory;
import com.edupack.filemovement.Model.FileRequest;
import com.edupack.filemovement.Model.FileTransfer;
import com.edupack.filemovement.services.FileMovementService;
import com.edupack.filemovement.services.commands.AddFileContentCommand;
import com.edupack.filemovement.services.commands.CreateFileCommand;
import com.edupack.filemovement.services.commands.CreateFileRequestCommand;
import com.edupack.filemovement.services.commands.CreateFileTransferCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Physical-file registry endpoints: files, requests, transfers and dashboard.
 */
@RestController
@Tag(name = "File Movement")
@RequestMapping("/v1/file-movement")
@AllArgsConstructor
public class FileMovementController {

    private final FileMovementService fileMovementService;

    @GetMapping("/files")
    @Operation(summary = "List registered files (pageable, optional search)")
    public ResponseEntity<Page<FileDetail>> listFiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(fileMovementService.findAllFiles(pageable, searchQuery));
    }

    @GetMapping("/files/{id}")
    @Operation(summary = "Get a registered file by id")
    public ResponseEntity<FileDetail> getFile(@PathVariable Long id) {
        return ResponseEntity.ok(fileMovementService.findFileById(id));
    }

    @PostMapping("/files")
    @Operation(summary = "Register a new physical file")
    public ResponseEntity<FileDetail> createFile(@Valid @RequestBody CreateFileCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileMovementService.createFile(command));
    }

    @PutMapping("/files/{id}")
    @Operation(summary = "Update a registered file")
    public ResponseEntity<FileDetail> updateFile(@PathVariable Long id, @Valid @RequestBody CreateFileCommand command) {
        return ResponseEntity.ok(fileMovementService.updateFile(id, command));
    }

    @PostMapping("/files/{id}/contents")
    @Operation(summary = "Append content/pages to a registered file")
    public ResponseEntity<FileContent> addContent(@PathVariable Long id,
                                                  @Valid @RequestBody AddFileContentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileMovementService.addContent(id, command));
    }

    @GetMapping("/requests")
    @Operation(summary = "List file requests (pageable, optional status filter)")
    public ResponseEntity<Page<FileRequest>> listRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(fileMovementService.findAllRequests(pageable, status));
    }

    @PostMapping("/requests")
    @Operation(summary = "Raise a borrow request for a physical file")
    public ResponseEntity<FileRequest> createRequest(@Valid @RequestBody CreateFileRequestCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileMovementService.createRequest(command));
    }

    @PostMapping("/requests/{id}/issue")
    @Operation(summary = "Issue the requested file to the requester")
    public ResponseEntity<FileRequest> issueRequest(@PathVariable Long id, @RequestParam String issuedBy) {
        return ResponseEntity.ok(fileMovementService.issueRequest(id, issuedBy));
    }

    @PostMapping("/requests/{id}/return")
    @Operation(summary = "Return a previously issued file")
    public ResponseEntity<FileRequest> returnFile(@PathVariable Long id) {
        return ResponseEntity.ok(fileMovementService.returnFile(id));
    }

    @GetMapping("/transfers")
    @Operation(summary = "List file transfers (pageable, optional status filter)")
    public ResponseEntity<Page<FileTransfer>> listTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        Pageable pageable = buildPageable(page, size, sort);
        return ResponseEntity.ok(fileMovementService.findAllTransfers(pageable, status));
    }

    @PostMapping("/transfers")
    @Operation(summary = "Initiate a file transfer to another user")
    public ResponseEntity<FileTransfer> createTransfer(@Valid @RequestBody CreateFileTransferCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileMovementService.createTransfer(command));
    }

    @PostMapping("/transfers/{id}/accept")
    @Operation(summary = "Accept a pending file transfer")
    public ResponseEntity<FileTransfer> acceptTransfer(@PathVariable Long id, @RequestParam String acceptedBy) {
        return ResponseEntity.ok(fileMovementService.acceptTransfer(id, acceptedBy));
    }

    @PostMapping("/transfers/{id}/decline")
    @Operation(summary = "Decline a pending file transfer")
    public ResponseEntity<FileTransfer> declineTransfer(@PathVariable Long id, @RequestParam String declinedBy) {
        return ResponseEntity.ok(fileMovementService.declineTransfer(id, declinedBy));
    }

    @GetMapping("/files/{id}/history")
    @Operation(summary = "Get the movement history of a file")
    public ResponseEntity<List<FileHistory>> getFileHistory(@PathVariable Long id) {
        return ResponseEntity.ok(fileMovementService.findByFileHistory(id));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "File movement counts for the dashboard")
    public ResponseEntity<Map<String, Long>> dashboard() {
        return ResponseEntity.ok(fileMovementService.dashboard());
    }

    private Pageable buildPageable(int page, int size, String[] sort) {
        if (sort == null || sort.length == 0) {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        }
        Sort sorting = Sort.by(Sort.Direction.fromString(sort.length > 1 ? sort[1] : "asc"), sort[0]);
        for (int i = 2; i + 1 < sort.length; i += 2) {
            sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
        }
        return PageRequest.of(page, size, sorting);
    }
}
