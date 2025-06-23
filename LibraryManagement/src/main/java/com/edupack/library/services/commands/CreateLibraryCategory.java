package com.edupack.library.services.commands;

import com.edupack.library.Models.LibraryBook;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import lombok.Data;

import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateLibraryCategory {
    @JsonIgnore
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

}
