package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.Models.enums.FineStatus;
import com.edupack.library.services.commands.CreateLibraryFine;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.Models
 * @DATE : 06/16/2025
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class LibraryFine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate issueDate;

    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private FineStatus status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrowing_record_id", nullable = false)
    private LibraryBorrowingRecord libraryBorrowingRecord;


    public static LibraryFine fromCommand(CreateLibraryFine createLibraryFine) {
        if (createLibraryFine == null) {
            return null;
        }
        LibraryFine fine = new LibraryFine();
        fine.update(createLibraryFine);
        return fine;
    }

    public void update(CreateLibraryFine createLibraryFine){
        this.setAmount(createLibraryFine.getAmount());
        this.setIssueDate(LocalDate.now());
        this.setStatus(createLibraryFine.getStatus());
    }
}
