package com.edupack.services.commands;

import com.edupack.Models.FileAccessPermission;
import com.edupack.Models.FileCategory;
import com.edupack.Models.FileTag;
import com.edupack.Models.FileVersion;
import com.edupack.Models.enums.AssociatedEntityType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services.commands
 * @DATE : 08/24/2025
 */
@Data
public class CreateFileMetadata {
    @JsonIgnore
    private Long id;

    private String originalFileName; // The name provided by the user during upload

    private String storedFileName;   // A unique name generated for storage (e.g., UUID.ext)
    private String fileExtension;    // e.g., "pdf", "docx", "jpg"
    private String mimeType;         // e.g., "application/pdf", "image/jpeg"
    private Long currentFileSize;    // Size of the current active version in bytes
    private LocalDateTime uploadDate;
    private String uploadedByUserId; // ID of the User who uploaded the file

    private Long category;

//    private Set<FileTag> tags;

    // For linking to other entities (polymorphic association example)
    // This approach allows a file to be associated with different types of entities
    private Long associatedEntityId;

    @Enumerated(EnumType.STRING)
    private AssociatedEntityType associatedEntityType; // e.g., STUDENT, LECTURER, COURSE, APPLICATION

    @OneToMany(mappedBy = "fileMetadata", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("versionNumber DESC") // Order by newest version first
    private List<Long> versions;

    @OneToMany(mappedBy = "fileMetadata", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Long> permissions;
}
