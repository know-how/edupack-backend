package com.edupack.filemovement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.filemovement.Model.FileTransfer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FileTransferRepository extends BaseDao<FileTransfer> {

    Page<FileTransfer> findByStatusOrderByIdDesc(String status, Pageable pageable);

    List<FileTransfer> findByToUserAndStatus(Long toUser, String status);

    long countByStatus(String status);
}
