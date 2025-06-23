package com.edupack.library.services;

import com.edupack.commons.service.DomainService;
import com.edupack.library.Models.LibraryBookReview;
import com.edupack.library.Models.LibraryBorrowingRecord;
import com.edupack.library.services.commands.CreateBorrowingRecord;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.library.services
 * @DATE : 06/19/2025
 */
public interface LibraryBorrowingRecordService extends DomainService<LibraryBorrowingRecord, CreateBorrowingRecord,CreateBorrowingRecord> {
}
