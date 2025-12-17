package com.edupack.internalaudit.api;

import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import com.edupack.internalaudit.Models.InternalAudit;
import com.edupack.internalaudit.services.InternalAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.api
 * @Date 29/09/2023
 */
@RestController
@Tag(name = "Internal Audit")
@RequestMapping("/v1/internal-audit")
public class InternalAuditController {

    private final InternalAuditService internalAuditService;

    public InternalAuditController(InternalAuditService internalAuditService) {
        this.internalAuditService = internalAuditService;
    }

    @GetMapping("/get-all-logs")
    @Operation(summary = "Get all logs")
    @ListenForAction(module = "Internal Audit", action = "Get All Logs")
    public Collection<InternalAudit> getAllLogs(){
        return internalAuditService.findAll();
    }

    @DeleteMapping("/delete-log/{logId}")
    @Operation(summary = "Permanently Delete log")
    @ListenForAction(module = "Internal Audit", action = "Delete Log")
    public ResponseEntity<Void> delete(@PathVariable long logId) {
        internalAuditService.delete(logId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/soft-delete-log/{logId}")
    @Operation(summary = "Delete Log")
    @ListenForAction(module = "Internal Audit", action = "Soft Delete Log")
    public ResponseEntity<Void> softDelete(@PathVariable long logId) {
        internalAuditService.pseudoDelete(logId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}