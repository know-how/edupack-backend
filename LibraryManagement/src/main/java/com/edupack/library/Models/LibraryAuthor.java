package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.services.commands.CreateLibraryAuthor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.Models
 * @DATE : 06/15/2025
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class LibraryAuthor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String biography;

    @ManyToMany(mappedBy = "authors")
    private Set<LibraryBook> books;

    public static LibraryAuthor fromCommand(CreateLibraryAuthor command) {
        if (command == null) {
            return null;
        }
        LibraryAuthor author = new LibraryAuthor();
        author.update(command);
        return author;
    }

    public void update(CreateLibraryAuthor command) {
        this.setName(command.getName());
        this.setBiography(command.getBiography());
    }
}