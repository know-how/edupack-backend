package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.services.commands.CreateLibraryBook;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Year;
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
public class LibraryBook extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String isbn;

    @Column(nullable = false)
    private String title;

    private String description;
    private String publisher;
    private Year publicationYear;
    private int availableCopies; // Total copies available for borrowing

    // A book can have multiple authors, and an author can write multiple books
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<LibraryAuthor> authors;

    // A book can belong to multiple categories
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "book_categories",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<LibraryCategory> categories;

    // Each book has one digital file associated with it
    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ELibraryDigitalFile digitalFile;

    public static LibraryBook fromCommand(CreateLibraryBook createLibraryBook){
        if(createLibraryBook == null){
            return null;
        }
        LibraryBook libraryBook = new LibraryBook();
        libraryBook.update(createLibraryBook);
        return libraryBook;
    }

    public void update(CreateLibraryBook createLibraryBook){
        this.setTitle(createLibraryBook.getTitle());
        this.setDescription(createLibraryBook.getDescription());
        this.setAvailableCopies(createLibraryBook.getAvailableCopies());
        this.setPublisher(createLibraryBook.getPublisher());
        this.setPublicationYear(createLibraryBook.getPublicationYear());
    }
}
