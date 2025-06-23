package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.services.commands.CreateLibraryCategory;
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
public class LibraryCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @ManyToMany(mappedBy = "categories")
    private Set<LibraryBook> books;

    public static LibraryCategory fromCommand(CreateLibraryCategory command) {
        if (command == null) {
            return null;
        }
        LibraryCategory category = new LibraryCategory();
        category.update(command);
        return category;
    }

    public void update(CreateLibraryCategory command) {
        this.setName(command.getName());
    }
}
