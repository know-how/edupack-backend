package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Repositories.ELibraryDigitalFileRepository;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.services.LibraryBookService;
import com.edupack.library.services.commands.CreateLibraryBook;
import lombok.val;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/21/2025
 */
public class LibraryBookServiceImpl extends DomainServiceImpl<LibraryBook, CreateLibraryBook, CreateLibraryBook> implements LibraryBookService {
    private final LibraryBookRepository libraryBookRepository;
    private final ELibraryDigitalFileRepository libraryDigitalFileRepository;

    public LibraryBookServiceImpl(LibraryBookRepository libraryBookRepository, ELibraryDigitalFileRepository libraryDigitalFileRepository) {
        super(libraryBookRepository);
        this.libraryBookRepository = libraryBookRepository;
        this.libraryDigitalFileRepository = libraryDigitalFileRepository;
    }


    @Override
    protected Class<LibraryBook> getEntityClass() {
        return null;
    }

    @Override
    public LibraryBook create(CreateLibraryBook createLibraryBook) {
        try{
            val book = LibraryBook.fromCommand(createLibraryBook);
            if(createLibraryBook.getDigitalFile() != null){
                val eFile = libraryDigitalFileRepository.findById(createLibraryBook.getDigitalFile())
                        .orElseThrow(()-> new RecordNotFoundException("DigitalFile not found"));
                book.setDigitalFile(eFile);
            }
            return libraryBookRepository.save(book);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LibraryBook update(CreateLibraryBook createLibraryBook) {
        try{
            val book = findById(createLibraryBook.getId());
            book.update(createLibraryBook);
            if(createLibraryBook.getDigitalFile() != null){
                val eFile = libraryDigitalFileRepository.findById(createLibraryBook.getDigitalFile())
                        .orElseThrow(()-> new RecordNotFoundException("DigitalFile not found"));
                book.setDigitalFile(eFile);
            }
            return libraryBookRepository.save(book);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
