package com.edupack.library.services.commands;

import com.edupack.library.Models.LibraryBook;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateLibraryAuthor {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Name should be provide")
    private String name;

    @NotBlank(message = "Biograph should be provide")
    private String biography;

//    @ManyToMany(mappedBy = "authors")
//    private Set<Long> books;
}
