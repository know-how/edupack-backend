package com.edupack.library.services.commands;

import com.edupack.library.Models.LibraryBook;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateDigitalFile {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Book should be provided")
    private Long book;

    @NotBlank(message = "format should be provided")
    private String format;

    @NotBlank(message = "fileUrl should be provided")
    private String fileUrl;

    @NotBlank(message = "File size should be provided")
    private double fileSizeInMb;
}
