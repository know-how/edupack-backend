package com.edupack.library.services.commands;

import com.edupack.library.Models.ELibraryDigitalFile;
import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Models.enums.BorrowingStatus;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.Year;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateLibraryBook {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Isbn should be provided")
    private String isbn;

    @NotBlank(message = "Title should be provided")
    private String title;

    private String description;

    private String publisher;

    private Year publicationYear;

    private int availableCopies;

    private Long digitalFile;

}
