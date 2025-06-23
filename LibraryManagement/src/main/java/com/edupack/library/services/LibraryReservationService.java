package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryReservation;
import com.edupack.library.services.commands.CreateLibraryReservation;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
public interface LibraryReservationService extends DomainService<LibraryReservation, CreateLibraryReservation,CreateLibraryReservation> {
}
