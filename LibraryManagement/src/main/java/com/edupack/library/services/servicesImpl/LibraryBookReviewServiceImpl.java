package com.edupack.library.services.servicesImpl;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.library.Models.LibraryBookReview;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.Repositories.LibraryBookReviewRepository;
import com.edupack.library.services.LibraryBookReviewService;
import com.edupack.library.services.commands.CreateBookReview;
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
public class LibraryBookReviewServiceImpl extends DomainServiceImpl<LibraryBookReview, CreateBookReview,CreateBookReview> implements
        LibraryBookReviewService {
    private final UserRepository userRepository;
    private final LibraryBookReviewRepository libraryBookReviewRepository;
    private final LibraryBookRepository libraryBookRepository;

    public LibraryBookReviewServiceImpl(UserRepository userRepository, LibraryBookReviewRepository libraryBookReviewRepository, LibraryBookRepository libraryBookRepository) {
        super(libraryBookReviewRepository);
        this.userRepository = userRepository;
        this.libraryBookReviewRepository = libraryBookReviewRepository;
        this.libraryBookRepository = libraryBookRepository;
    }

    @Override
    protected Class<LibraryBookReview> getEntityClass() {
        return null;
    }

    @Override
    public LibraryBookReview create(CreateBookReview createBookReview) {
        try{
            val user = userRepository.findById(createBookReview.getUser())
                    .orElseThrow(()->new RuntimeException("User not found"));
            val book = libraryBookRepository.findById(createBookReview.getBook())
                    .orElseThrow(()->new RuntimeException("Book not found"));
            val review = LibraryBookReview.fromCommand(createBookReview);
            review.setUser(user);
            review.setBook(book);
            return libraryBookReviewRepository.save(review);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LibraryBookReview update(CreateBookReview createBookReview) {
        try{
            val user = userRepository.findById(createBookReview.getUser())
                    .orElseThrow(()->new RuntimeException("User not found"));
            val book = libraryBookRepository.findById(createBookReview.getBook())
                    .orElseThrow(()->new RuntimeException("Book not found"));
            val review = findById(createBookReview.getId());
            review.setUser(user);
            review.setBook(book);
            return libraryBookReviewRepository.save(review);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
