package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.services.commands.CreateBookReview;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.Models
 * @DATE : 06/16/2025
 */
@Entity
@Table(name = "library_book_reviews", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "book_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class LibraryBookReview extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private LibraryBook book;

    @Column(nullable = false)
    private int rating;

    @Lob
    private String comment;

    private LocalDateTime reviewDate;

    public static LibraryBookReview fromCommand(CreateBookReview command) {
        if (command == null) {
            return null;
        }
        LibraryBookReview review = new LibraryBookReview();
        review.setRating(command.getRating());
        review.setComment(command.getComment());
        review.setReviewDate(LocalDateTime.now());
        return review;
    }
}
