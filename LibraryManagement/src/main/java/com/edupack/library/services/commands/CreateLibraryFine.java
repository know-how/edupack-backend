package com.edupack.library.services.commands;

import com.edupack.library.Models.enums.FineStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.commands
 * @DATE : 06/17/2025
 */
@Data
public class CreateLibraryFine {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Amount should be provided")
    private BigDecimal amount;

    @NotBlank(message = "Issued date should be provided")
    private LocalDate issueDate;

    @NotBlank(message = "Amount should be provided")
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private FineStatus status;

    @NotBlank(message = "Borrowing Record should be provided")
    private Long borrowingRecord;
}
