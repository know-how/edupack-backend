package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryReservation;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.Repositories.LibraryReservationRepository;
import com.edupack.library.services.LibraryReservationService;
import com.edupack.library.services.commands.CreateLibraryReservation;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/21/2025
 */
@Service
public class LibraryReservationServiceImpl extends DomainServiceImpl<LibraryReservation, CreateLibraryReservation,CreateLibraryReservation> implements
        LibraryReservationService {
    private final LibraryReservationRepository libraryReservationRepository;
    private final LibraryBookRepository libraryBookRepository;
    private final UserRepository userRepository;

    public LibraryReservationServiceImpl(LibraryReservationRepository libraryReservationRepository, LibraryBookRepository libraryBookRepository, UserRepository userRepository) {
        super(libraryReservationRepository);
        this.libraryReservationRepository = libraryReservationRepository;
        this.libraryBookRepository = libraryBookRepository;
        this.userRepository = userRepository;
    }

    @Override
    public LibraryReservation create(CreateLibraryReservation createLibraryReservation) {
        try {
            val user = userRepository.findById(createLibraryReservation.getUser())
                    .orElseThrow(()-> new RecordNotFoundException("user not found"));
            val book = libraryBookRepository.findById(createLibraryReservation.getBook())
                    .orElseThrow(()-> new RecordNotFoundException("book not found"));
            LibraryReservation libraryReservation = LibraryReservation.fromCommand(createLibraryReservation);
            libraryReservation.setBook(book);
            libraryReservation.setUser(user);
            return libraryReservationRepository.save(libraryReservation);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LibraryReservation update(CreateLibraryReservation createLibraryReservation) {
        try {
            val user = userRepository.findById(createLibraryReservation.getUser())
                    .orElseThrow(()-> new RecordNotFoundException("user not found"));
            val book = libraryBookRepository.findById(createLibraryReservation.getBook())
                    .orElseThrow(()-> new RecordNotFoundException("book not found"));
            LibraryReservation libraryReservation = findById(createLibraryReservation.getId());
            libraryReservation.setBook(book);
            libraryReservation.setUser(user);
            return libraryReservationRepository.save(libraryReservation);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<LibraryReservation> getEntityClass() {
        return null;
    }
}
