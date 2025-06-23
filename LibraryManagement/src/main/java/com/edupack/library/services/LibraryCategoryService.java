package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryCategory;
import com.edupack.library.services.commands.CreateLibraryCategory;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
public interface LibraryCategoryService extends DomainService<LibraryCategory, CreateLibraryCategory,CreateLibraryCategory> {
}
