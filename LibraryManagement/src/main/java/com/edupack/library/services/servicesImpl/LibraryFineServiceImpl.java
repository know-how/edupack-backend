package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryFine;
import com.edupack.library.Repositories.LibraryBorrowingRecordRepository;
import com.edupack.library.Repositories.LibraryFineRepository;
import com.edupack.library.services.LibraryFineService;
import com.edupack.library.services.commands.CreateLibraryFine;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/21/2025
 */
@Service
public class LibraryFineServiceImpl extends DomainServiceImpl<LibraryFine, CreateLibraryFine, CreateLibraryFine> implements
        LibraryFineService {
    private final LibraryFineRepository libraryFineRepository;
    private final LibraryBorrowingRecordRepository libraryBorrowingRecordRepository;

    public LibraryFineServiceImpl(LibraryFineRepository libraryFineRepository, LibraryBorrowingRecordRepository libraryBorrowingRecordRepository) {
        super(libraryFineRepository);
        this.libraryFineRepository = libraryFineRepository;
        this.libraryBorrowingRecordRepository = libraryBorrowingRecordRepository;
    }

    @Override
    protected Class<LibraryFine> getEntityClass() {
        return null;
    }

    @Override
    public LibraryFine create(CreateLibraryFine createLibraryFine) {
        try{
            val libriaryBorrowingRecord = libraryBorrowingRecordRepository.findById(createLibraryFine.getBorrowingRecord())
                    .orElseThrow(()->new RecordNotFoundException("Library Borrowing Record Not Found"));
            val libraryFine = LibraryFine.fromCommand(createLibraryFine);
            libraryFine.setLibraryBorrowingRecord(libriaryBorrowingRecord);
            return libraryFineRepository.save(libraryFine);
        }catch(Exception e){
            throw new  RuntimeException(e);
        }
    }

    @Override
    public LibraryFine update(CreateLibraryFine createLibraryFine) {
        try{
            val libriaryBorrowingRecord = libraryBorrowingRecordRepository.findById(createLibraryFine.getBorrowingRecord())
                    .orElseThrow(()->new RecordNotFoundException("Library Borrowing Record Not Found"));
            val libraryFine = findById(createLibraryFine.getId());
            libraryFine.update(createLibraryFine);
            libraryFine.setLibraryBorrowingRecord(libriaryBorrowingRecord);
            return libraryFineRepository.save(libraryFine);
        }catch(Exception e){
            throw new  RuntimeException(e);
        }
    }
}
