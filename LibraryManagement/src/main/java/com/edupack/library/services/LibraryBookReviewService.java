package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryBookReview;
import com.edupack.library.services.commands.CreateBookReview;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/21/2025
 */
public interface LibraryBookReviewService extends DomainService<LibraryBookReview, CreateBookReview,CreateBookReview> {
}
