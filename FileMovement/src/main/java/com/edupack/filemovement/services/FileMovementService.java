package com.edupack.filemovement.services;

import com.edupack.filemovement.Model.FileContent;
import com.edupack.filemovement.Model.FileDetail;
import com.edupack.filemovement.Model.FileHistory;
import com.edupack.filemovement.Model.FileRequest;
import com.edupack.filemovement.Model.FileTransfer;
import com.edupack.filemovement.services.commands.AddFileContentCommand;
import com.edupack.filemovement.services.commands.CreateFileCommand;
import com.edupack.filemovement.services.commands.CreateFileRequestCommand;
import com.edupack.filemovement.services.commands.CreateFileTransferCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * Physical-file registry: catalogue maintenance, borrow requests, issuance,
 * returns and transfers between users.
 */
public interface FileMovementService {

    Page<FileDetail> findAllFiles(Pageable pageable, String searchQuery);

    FileDetail findFileById(Long id);

    FileDetail createFile(CreateFileCommand command);

    FileDetail updateFile(Long id, CreateFileCommand command);

    FileContent addContent(Long fileId, AddFileContentCommand command);

    Page<FileRequest> findAllRequests(Pageable pageable, String status);

    FileRequest createRequest(CreateFileRequestCommand command);

    FileRequest issueRequest(Long requestId, String issuedBy);

    FileRequest returnFile(Long requestId);

    Page<FileTransfer> findAllTransfers(Pageable pageable, String status);

    FileTransfer createTransfer(CreateFileTransferCommand command);

    FileTransfer acceptTransfer(Long id, String acceptedBy);

    FileTransfer declineTransfer(Long id, String declinedBy);

    List<FileHistory> findByFileHistory(Long fileId);

    Map<String, Long> dashboard();
}
