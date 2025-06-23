package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.Models.enums.BorrowingStatus;
import com.edupack.library.services.commands.CreateBorrowingRecord;
import com.edupack.library.services.commands.CreateLibraryBook;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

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
public class LibraryBorrowingRecord extends BaseEntity {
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
    private LocalDate borrowDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    private BorrowingStatus status;

    public static LibraryBorrowingRecord fromCommand(CreateBorrowingRecord createBorrowingRecord) {
        if (createBorrowingRecord == null) {
            return null;
        }
        LibraryBorrowingRecord record = new LibraryBorrowingRecord();
        record.update(createBorrowingRecord);
        return record;
    }

    public void update(CreateBorrowingRecord createBorrowingRecord){
        this.setBorrowDate(LocalDate.now());
        this.setReturnDate(createBorrowingRecord.getReturnDate());
        this.setStatus(createBorrowingRecord.getStatus());
        this.setDueDate(createBorrowingRecord.getDueDate());
    }
}
