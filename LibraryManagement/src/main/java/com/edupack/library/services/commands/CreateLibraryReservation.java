package com.edupack.library.services.commands;

import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Models.enums.ReservationStatus;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateLibraryReservation {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "User should be provided")
    private Long user;

    @NotBlank(message = "Book should be provided")
    private Long book;

    private LocalDateTime reservationDate;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;
}
