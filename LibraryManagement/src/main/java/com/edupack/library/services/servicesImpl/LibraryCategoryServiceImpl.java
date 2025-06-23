package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryCategory;
import com.edupack.library.Repositories.LibraryCategoryRepository;
import com.edupack.library.services.LibraryCategoryService;
import com.edupack.library.services.commands.CreateLibraryCategory;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/21/2025
 */
@Service
public class LibraryCategoryServiceImpl extends DomainServiceImpl<LibraryCategory, CreateLibraryCategory, CreateLibraryCategory> implements
        LibraryCategoryService {
    private final LibraryCategoryRepository libraryCategoryRepository;

    public LibraryCategoryServiceImpl(LibraryCategoryRepository libraryCategoryRepository) {
        super(libraryCategoryRepository);
        this.libraryCategoryRepository = libraryCategoryRepository;
    }

    @Override
    protected Class<LibraryCategory> getEntityClass() {
        return null;
    }

    @Override
    public LibraryCategory create(CreateLibraryCategory createLibraryCategory) {
        try{
            if(libraryCategoryRepository.existsByName(createLibraryCategory.getName())){
                throw new InvalidRequestException("Category with name : '"+createLibraryCategory.getName()+"' already exists");
            }
            val category = LibraryCategory.fromCommand(createLibraryCategory);
            return libraryCategoryRepository.save(category);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LibraryCategory update(CreateLibraryCategory createLibraryCategory) {
        try{
            if(libraryCategoryRepository.existsByNameAndIdIsNot(createLibraryCategory.getName(),createLibraryCategory.getId())){
                throw new InvalidRequestException("Category with name : '"+createLibraryCategory.getName()+"' already exists");
            }
            val category = findById(createLibraryCategory.getId());
            category.update(createLibraryCategory);
            return libraryCategoryRepository.save(category);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
