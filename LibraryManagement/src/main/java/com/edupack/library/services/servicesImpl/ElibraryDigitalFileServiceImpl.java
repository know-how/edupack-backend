package com.edupack.library.services.servicesImpl;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.ELibraryDigitalFile;
import com.edupack.library.Repositories.ELibraryDigitalFileRepository;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.services.ElibraryDigitalFileService;
import com.edupack.library.services.commands.CreateDigitalFile;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services.servicesImpl
 * @DATE : 06/19/2025
 */
@Service
public class ElibraryDigitalFileServiceImpl extends DomainServiceImpl<ELibraryDigitalFile, CreateDigitalFile,CreateDigitalFile> implements ElibraryDigitalFileService {
    private final ELibraryDigitalFileRepository eLibraryDigitalFileRepository;
    private final LibraryBookRepository libraryBookRepository;

    public ElibraryDigitalFileServiceImpl(ELibraryDigitalFileRepository eLibraryDigitalFileRepository, LibraryBookRepository libraryBookRepository) {
        super(eLibraryDigitalFileRepository);
        this.eLibraryDigitalFileRepository = eLibraryDigitalFileRepository;
        this.libraryBookRepository = libraryBookRepository;
    }

    @Override
    public ELibraryDigitalFile create(CreateDigitalFile createDigitalFile) {
        try{
            val digitalFile = ELibraryDigitalFile.fromCommand(createDigitalFile);
            val book = libraryBookRepository.findById(createDigitalFile.getBook())
                            .orElseThrow(()->new RecordNotFoundException("Book not found"));
            digitalFile.setBook(book);
            return eLibraryDigitalFileRepository.save(digitalFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ELibraryDigitalFile update(CreateDigitalFile createDigitalFile) {
        try{
            val digitalFile = findById(createDigitalFile.getId());
            val book = libraryBookRepository.findById(createDigitalFile.getBook())
                    .orElseThrow(()->new RecordNotFoundException("Book not found"));
            digitalFile.setBook(book);
            return eLibraryDigitalFileRepository.save(digitalFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<ELibraryDigitalFile> getEntityClass() {
        return null;
    }
}
