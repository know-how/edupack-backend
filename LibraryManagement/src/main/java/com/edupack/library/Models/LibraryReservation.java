package com.edupack.library.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.library.Models.enums.ReservationStatus;
import com.edupack.library.services.commands.CreateLibraryReservation;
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
@Getter
@Setter
@NoArgsConstructor
public class LibraryReservation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private LibraryBook book;

    private LocalDateTime reservationDate;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    public static LibraryReservation fromCommand(CreateLibraryReservation createLibraryReservation) {
        if (createLibraryReservation == null) {
            return null;
        }
        LibraryReservation reservation = new LibraryReservation();
        reservation.update(createLibraryReservation);
        return reservation;
    }

    public void update(CreateLibraryReservation createLibraryReservation){
        this.setReservationDate(LocalDateTime.now());
        this.setStatus(createLibraryReservation.getStatus());
    }
}
