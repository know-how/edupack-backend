package com.edupack.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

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
public class FileAccessPermission extends BaseEntity {

    private String userId; // Or a reference to a User entity if you prefer
    private String roleId; // Or a reference to a Role entity
    @Enumerated(EnumType.STRING)
    private AccessLevel accessLevel; // READ, WRITE, DELETE, NONE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_metadata_id")
    private FileMetadata fileMetadata;
}