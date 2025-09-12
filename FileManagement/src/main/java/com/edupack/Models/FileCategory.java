package com.edupack.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Models.enums
 * @DATE : 06/25/2025
 */
@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FileCategory extends BaseEntity {
    private String name; // e.g., "Student Transcripts", "Course Materials", "HR Documents"
    private String description;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<FileMetadata> files;
}
