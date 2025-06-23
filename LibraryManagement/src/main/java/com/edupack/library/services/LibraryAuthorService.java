package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryAuthor;
import com.edupack.library.services.commands.CreateLibraryAuthor;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
public interface LibraryAuthorService extends DomainService<LibraryAuthor, CreateLibraryAuthor, CreateLibraryAuthor> {
}
