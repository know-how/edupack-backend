package com.edupack.commons.DTO;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.commons.DTO
 * @DATE : 11/24/2025
 */
@Data
public class BatchDeleteDTO {
    /**
     * A list of entity IDs to be processed for deletion.
     * The @NotEmpty annotation ensures that the client cannot send an empty or null list,
     * preventing unnecessary processing.
     */
    @NotEmpty(message = "The list of IDs cannot be empty.")
    private List<Long> ids;
}
