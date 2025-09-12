package com.edupack.Models;

import com.edupack.Models.enums.AssociatedEntityType;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Models
 * @DATE : 06/25/2025
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadata extends BaseEntity {

    private String originalFileName; // The name provided by the user during upload
    private String storedFileName;   // A unique name generated for storage (e.g., UUID.ext)
    private String fileExtension;    // e.g., "pdf", "docx", "jpg"
    private String mimeType;         // e.g., "application/pdf", "image/jpeg"
    private Long currentFileSize;    // Size of the current active version in bytes
    private LocalDateTime uploadDate;
    private String uploadedByUserId; // ID of the User who uploaded the file

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private FileCategory category;

    @ManyToMany
    @JoinTable(
            name = "file_metadata_tag",
            joinColumns = @JoinColumn(name = "file_metadata_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<FileTag> tags;

    // For linking to other entities (polymorphic association example)
    // This approach allows a file to be associated with different types of entities
    private Long associatedEntityId;
    @Enumerated(EnumType.STRING)
    private AssociatedEntityType associatedEntityType; // e.g., STUDENT, LECTURER, COURSE, APPLICATION

    @OneToMany(mappedBy = "fileMetadata", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("versionNumber DESC") // Order by newest version first
    private List<FileVersion> versions;

    @OneToMany(mappedBy = "fileMetadata", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FileAccessPermission> permissions;
}
