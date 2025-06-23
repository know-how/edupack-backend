package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.services.commands.CreateLibraryBook;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
@Service
public interface LibraryBookService extends DomainService<LibraryBook, CreateLibraryBook, CreateLibraryBook> {
}
