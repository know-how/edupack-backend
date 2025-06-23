package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryBookReview;
import com.edupack.library.Models.LibraryBorrowingRecord;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.Repositories.LibraryBorrowingRecordRepository;
import com.edupack.library.services.LibraryBorrowingRecordService;
import com.edupack.library.services.commands.CreateBorrowingRecord;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/20/2025
 */
@Service
public class LibraryBorrowingRecordServiceImpl extends DomainServiceImpl<LibraryBorrowingRecord, CreateBorrowingRecord,CreateBorrowingRecord> implements
        LibraryBorrowingRecordService {
    private final LibraryBorrowingRecordRepository libraryBorrowingRecordRepository;
    private final UserRepository  userRepository;
    private final LibraryBookRepository  libraryBookRepository;

    public LibraryBorrowingRecordServiceImpl(LibraryBorrowingRecordRepository libraryBorrowingRecordRepository, UserRepository userRepository, LibraryBookRepository libraryBookRepository) {
        super(libraryBorrowingRecordRepository);
        this.libraryBorrowingRecordRepository = libraryBorrowingRecordRepository;
        this.userRepository = userRepository;
        this.libraryBookRepository = libraryBookRepository;
    }

    @Override
    protected Class<LibraryBorrowingRecord> getEntityClass() {
        return null;
    }

    @Override
    public LibraryBorrowingRecord create(CreateBorrowingRecord createBorrowingRecord) {
        try {
            val user = userRepository.findById(createBorrowingRecord.getUser())
                    .orElseThrow(() -> new RecordNotFoundException("User not found"));
            val book = libraryBookRepository.findById(createBorrowingRecord.getBook())
                    .orElseThrow(()-> new RecordNotFoundException("Book not found"));
            val borrowingBook = LibraryBorrowingRecord.fromCommand(createBorrowingRecord);
            borrowingBook.setUser(user);
            borrowingBook.setBook(book);
            return  libraryBorrowingRecordRepository.save(borrowingBook);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public LibraryBorrowingRecord update(CreateBorrowingRecord createBorrowingRecord) {
        try {
            val user = userRepository.findById(createBorrowingRecord.getUser())
                    .orElseThrow(() -> new RecordNotFoundException("User not found"));
            val book = libraryBookRepository.findById(createBorrowingRecord.getBook())
                    .orElseThrow(()-> new RecordNotFoundException("Book not found"));
            val borrowingBook = findById(createBorrowingRecord.getId());
            borrowingBook.setUser(user);
            borrowingBook.setBook(book);
            return  libraryBorrowingRecordRepository.save(borrowingBook);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
