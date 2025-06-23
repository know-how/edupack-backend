package com.edupack.library.services.servicesImpl;

import com.edupack.commons.service.DomainService;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryAuthor;
import com.edupack.library.Repositories.LibraryAuthorRepository;
import com.edupack.library.services.LibraryAuthorService;
import com.edupack.library.services.commands.CreateLibraryAuthor;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/21/2025
 */
@Service
public class LibraryAuthorServiceImpl extends DomainServiceImpl<LibraryAuthor, CreateLibraryAuthor, CreateLibraryAuthor> implements
        LibraryAuthorService {
    private final LibraryAuthorRepository libraryAuthorRepository;
    public LibraryAuthorServiceImpl(LibraryAuthorRepository libraryAuthorRepository) {
        super(libraryAuthorRepository);
        this.libraryAuthorRepository = libraryAuthorRepository;
    }

    @Override
    protected Class<LibraryAuthor> getEntityClass() {
        return null;
    }

    @Override
    public LibraryAuthor create(CreateLibraryAuthor createLibraryAuthor) {
        try{
            val author = LibraryAuthor.fromCommand(createLibraryAuthor);
            return libraryAuthorRepository.save(author);
        }catch(Exception e){
            throw new  RuntimeException(e);
        }
    }

    @Override
    public LibraryAuthor update(CreateLibraryAuthor createLibraryAuthor) {
        try{
            val author = findById(createLibraryAuthor.getId());
            author.update(createLibraryAuthor);
            return libraryAuthorRepository.save(author);
        }catch(Exception e){
            throw new  RuntimeException(e);
        }
    }
}
