package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryFine;
import com.edupack.library.services.commands.CreateLibraryFine;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
public interface LibraryFineService extends DomainService<LibraryFine, CreateLibraryFine,CreateLibraryFine> {
}
