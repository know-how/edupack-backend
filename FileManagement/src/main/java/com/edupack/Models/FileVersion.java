package com.edupack.Models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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
public class FileVersion {


    private String versionFileName; // The unique name for this specific version in storage
    private int versionNumber;
    private Long fileSize; // Size of this specific version in bytes
    private LocalDateTime uploadDate;
    private String uploadedByUserId; // User who uploaded this version
    private String changeLog; // Brief description of changes in this version

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_metadata_id")
    private FileMetadata fileMetadata;
}
