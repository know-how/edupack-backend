package com.edupack.api;
import com.edupack.Models.FileTag;
import com.edupack.services.FileTagService;
import com.edupack.services.commands.CreateFileTag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.api
 * @DATE : 08/24/2025
 */
@RestController
@RequestMapping("/v1/file-management")
public class FileTagController {
    private final FileTagService fileTagService;

    public FileTagController(FileTagService fileTagService) {
        this.fileTagService = fileTagService;
    }

    @PostMapping("/file-create-file-tag")
    @Operation(summary="Create  file tag")
    public FileTag create(@RequestBody CreateFileTag createFileTag) {
        return fileTagService.create(createFileTag);
    }

    @GetMapping("/all-file-tag")
    @Operation(summary="Get all  fileTag")
    public Collection<FileTag> getAllFileTag() {
        return fileTagService.findAllAndDeletedIsFalse();
    }

    @PutMapping("/update-file-tag/{fileTagId}")
    @Operation(summary="Update  fileTag")
    public FileTag update(@RequestBody CreateFileTag createFileTag, @PathVariable long fileTagId) {
        createFileTag.setId(fileTagId);
        return fileTagService.update(createFileTag);
    }

    @Operation(summary = "Activate/Deactivate FileTag")
    @GetMapping("/activate-file-tag/{fileTagId}/{status}")
    public FileTag activateFileTag(
            @PathVariable("fileTagId") Long fileTagId,
            @PathVariable("status") boolean status) {
        return fileTagService.activateOrDeactivate(fileTagId, status);
    }

    @GetMapping("/get-file-tag-by-id/{fileTagId}")
    @Operation(summary = "Get fileTag by id")
    public FileTag getFileTagById(@PathVariable long fileTagId) {
        return fileTagService.findById(fileTagId);
    }

    @DeleteMapping("/delete-file-tag/{fileTagId}")
    @Operation(summary = "Permanently Delete fileTag")
    public void delete(@PathVariable long fileTagId) {
        fileTagService.delete(fileTagId);
    }

    @DeleteMapping("/soft-delete-file-tag/{fileTagId}")
    @Operation(summary = "Delete fileTag")
    public void softDelete(@PathVariable long fileTagId) {
        fileTagService.pseudoDelete(fileTagId);
    }
}
