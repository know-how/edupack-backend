package com.edupack.filemovement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.filemovement.Model.FileRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FileRequestRepository extends BaseDao<FileRequest> {

    Page<FileRequest> findByStatusOrderByIdDesc(String status, Pageable pageable);

    Page<FileRequest> findByUserIdOrderByIdDesc(Long userId, Pageable pageable);

    long countByStatus(String status);
}
