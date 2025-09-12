package com.edupack.services.commands;

import com.edupack.Models.FileMetadata;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.services.commands
 * @DATE : 08/24/2025
 */
@Data
public class CreateFileCategory {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Category name should be provided")
    private String name; // e.g., "Student Transcripts", "Course Materials", "HR Documents"


    private String description;

    @NotBlank(message = "Metadate should be provides")
    private List<Long> files;
}
