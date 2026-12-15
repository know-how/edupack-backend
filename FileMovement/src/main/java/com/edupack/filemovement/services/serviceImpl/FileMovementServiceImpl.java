package com.edupack.filemovement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.filemovement.Model.FileContent;
import com.edupack.filemovement.Model.FileDetail;
import com.edupack.filemovement.Model.FileHistory;
import com.edupack.filemovement.Model.FileRequest;
import com.edupack.filemovement.Model.FileTransfer;
import com.edupack.filemovement.Repositories.FileContentRepository;
import com.edupack.filemovement.Repositories.FileDetailRepository;
import com.edupack.filemovement.Repositories.FileHistoryRepository;
import com.edupack.filemovement.Repositories.FileRequestRepository;
import com.edupack.filemovement.Repositories.FileTransferRepository;
import com.edupack.filemovement.services.FileMovementService;
import com.edupack.filemovement.services.commands.AddFileContentCommand;
import com.edupack.filemovement.services.commands.CreateFileCommand;
import com.edupack.filemovement.services.commands.CreateFileRequestCommand;
import com.edupack.filemovement.services.commands.CreateFileTransferCommand;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Default implementation of the physical-file registry workflow.
 */
@Service
@AllArgsConstructor
public class FileMovementServiceImpl implements FileMovementService {

    public static final String FILE_AVAILABLE = "AVAILABLE";
    public static final String FILE_ISSUED = "ISSUED";
    public static final String REQUEST_PENDING = "PENDING";
    public static final String REQUEST_GRANTED = "GRANTED";
    public static final String REQUEST_RETURNED = "RETURNED";
    public static final String TRANSFER_PENDING = "PENDING";
    public static final String TRANSFER_ACCEPTED = "ACCEPTED";
    public static final String TRANSFER_DECLINED = "DECLINED";
    public static final String HISTORY_BORROWED = "Borrowed";
    public static final String HISTORY_RETURNED = "RETURNED";
    public static final String HISTORY_TRANSFERRED = "Transferred";
    public static final String HISTORY_DECLINED_TRANSFER = "Declined transfer";

    private final FileDetailRepository fileDetailRepository;
    private final FileContentRepository fileContentRepository;
    private final FileRequestRepository fileRequestRepository;
    private final FileHistoryRepository fileHistoryRepository;
    private final FileTransferRepository fileTransferRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<FileDetail> findAllFiles(Pageable pageable, String searchQuery) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return fileDetailRepository.findAll(pageable);
        }
        return fileDetailRepository.search(searchQuery.trim(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public FileDetail findFileById(Long id) {
        return fileDetailRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("File not found: " + id));
    }

    @Override
    @Transactional
    public FileDetail createFile(CreateFileCommand command) {
        if (command == null) {
            throw new InvalidRequestException("File payload is required");
        }
        String fileName = requireText(command.fileName(), "File name is required");
        String serialNo = requireText(command.serialNo(), "Serial number is required");
        if (fileDetailRepository.existsBySerialNoIgnoreCase(serialNo)) {
            throw new InvalidRequestException("A file with serial number " + serialNo + " already exists");
        }
        FileDetail file = new FileDetail();
        file.setFileName(fileName);
        file.setFileType(trimToNull(command.fileType()));
        file.setSerialNo(serialNo);
        file.setDescription(trimToNull(command.description()));
        file.setStatus(FILE_AVAILABLE);
        return fileDetailRepository.save(file);
    }

    @Override
    @Transactional
    public FileDetail updateFile(Long id, CreateFileCommand command) {
        if (command == null) {
            throw new InvalidRequestException("File payload is required");
        }
        FileDetail file = findFileById(id);
        String fileName = requireText(command.fileName(), "File name is required");
        String serialNo = requireText(command.serialNo(), "Serial number is required");
        fileDetailRepository.findBySerialNoIgnoreCase(serialNo)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("A file with serial number " + serialNo + " already exists");
                });
        file.setFileName(fileName);
        file.setFileType(trimToNull(command.fileType()));
        file.setSerialNo(serialNo);
        file.setDescription(trimToNull(command.description()));
        return fileDetailRepository.save(file);
    }

    @Override
    @Transactional
    public FileContent addContent(Long fileId, AddFileContentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("File content payload is required");
        }
        FileDetail file = findFileById(fileId);
        String content = requireText(command.content(), "Content is required");
        double pages = command.pages() == null ? 0.0 : command.pages();
        if (pages < 0) {
            throw new InvalidRequestException("Pages cannot be negative");
        }
        FileContent fileContent = new FileContent();
        fileContent.setFileDetail(file);
        fileContent.setContent(content);
        fileContent.setPages(pages);
        return fileContentRepository.save(fileContent);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FileRequest> findAllRequests(Pageable pageable, String status) {
        if (status == null || status.isBlank()) {
            return fileRequestRepository.findAll(pageable);
        }
        return fileRequestRepository.findByStatusOrderByIdDesc(status.trim().toUpperCase(Locale.ROOT), pageable);
    }

    @Override
    @Transactional
    public FileRequest createRequest(CreateFileRequestCommand command) {
        if (command == null) {
            throw new InvalidRequestException("File request payload is required");
        }
        if (command.userId() == null) {
            throw new InvalidRequestException("User id is required");
        }
        String fileName = requireText(command.fileName(), "File name is required");
        String serialNo = trimToNull(command.serialNo());
        FileRequest request = new FileRequest();
        request.setUserId(command.userId());
        request.setFileName(fileName);
        request.setFileType(trimToNull(command.fileType()));
        request.setSerialNo(serialNo);
        request.setDescription(trimToNull(command.description()));
        request.setStatus(REQUEST_PENDING);
        if (serialNo != null) {
            fileDetailRepository.findBySerialNoIgnoreCase(serialNo).ifPresent(request::setFileDetail);
        }
        return fileRequestRepository.save(request);
    }

    @Override
    @Transactional
    public FileRequest issueRequest(Long requestId, String issuedBy) {
        FileRequest request = findRequest(requestId);
        if (!REQUEST_PENDING.equals(request.getStatus())) {
            throw new InvalidRequestException("Request " + requestId + " is not PENDING");
        }
        FileDetail file = resolveRequestFile(request);
        boolean ownedByRequester = file.getIssuedTo() != null && file.getIssuedTo().equals(request.getUserId());
        if (!FILE_AVAILABLE.equals(file.getStatus()) && !ownedByRequester) {
            throw new InvalidRequestException("File " + file.getSerialNo() + " is not AVAILABLE");
        }
        request.setStatus(REQUEST_GRANTED);
        request.setFileDetail(file);
        file.setStatus(FILE_ISSUED);
        file.setIssuedTo(request.getUserId());
        fileDetailRepository.save(file);
        FileRequest saved = fileRequestRepository.save(request);
        recordHistory(file, saved, request.getUserId(), LocalDate.now(), issuedBy, HISTORY_BORROWED);
        return saved;
    }

    @Override
    @Transactional
    public FileRequest returnFile(Long requestId) {
        FileRequest request = findRequest(requestId);
        if (!REQUEST_GRANTED.equals(request.getStatus())) {
            throw new InvalidRequestException("Request " + requestId + " is not GRANTED");
        }
        FileDetail file = resolveRequestFile(request);
        request.setStatus(REQUEST_RETURNED);
        file.setStatus(FILE_AVAILABLE);
        file.setIssuedTo(null);
        fileDetailRepository.save(file);
        FileRequest saved = fileRequestRepository.save(request);
        recordHistory(file, saved, request.getUserId(), LocalDate.now(), null, HISTORY_RETURNED);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FileTransfer> findAllTransfers(Pageable pageable, String status) {
        if (status == null || status.isBlank()) {
            return fileTransferRepository.findAll(pageable);
        }
        return fileTransferRepository.findByStatusOrderByIdDesc(status.trim().toUpperCase(Locale.ROOT), pageable);
    }

    @Override
    @Transactional
    public FileTransfer createTransfer(CreateFileTransferCommand command) {
        if (command == null) {
            throw new InvalidRequestException("File transfer payload is required");
        }
        if (command.fileDetailId() == null) {
            throw new InvalidRequestException("File id is required");
        }
        if (command.fromUser() == null || command.toUser() == null) {
            throw new InvalidRequestException("Both from and to users are required");
        }
        if (command.transferDate() == null) {
            throw new InvalidRequestException("Transfer date is required");
        }
        FileDetail file = fileDetailRepository.findById(command.fileDetailId())
                .orElseThrow(() -> new RecordNotFoundException("File not found: " + command.fileDetailId()));
        if (!FILE_ISSUED.equals(file.getStatus()) && !FILE_AVAILABLE.equals(file.getStatus())) {
            throw new InvalidRequestException("File " + file.getSerialNo() + " must be ISSUED or AVAILABLE to transfer");
        }
        FileTransfer transfer = new FileTransfer();
        transfer.setFileDetail(file);
        transfer.setFromUser(command.fromUser());
        transfer.setToUser(command.toUser());
        transfer.setTransferDate(command.transferDate());
        transfer.setNotes(trimToNull(command.notes()));
        transfer.setStatus(TRANSFER_PENDING);
        return fileTransferRepository.save(transfer);
    }

    @Override
    @Transactional
    public FileTransfer acceptTransfer(Long id, String acceptedBy) {
        FileTransfer transfer = findTransfer(id);
        if (!TRANSFER_PENDING.equals(transfer.getStatus())) {
            throw new InvalidRequestException("Transfer " + id + " is not PENDING");
        }
        FileDetail file = transfer.getFileDetail();
        if (file == null) {
            throw new RecordNotFoundException("File not found for transfer: " + id);
        }
        if (!FILE_ISSUED.equals(file.getStatus()) && !FILE_AVAILABLE.equals(file.getStatus())) {
            throw new InvalidRequestException("File " + file.getSerialNo() + " must be ISSUED or AVAILABLE to transfer");
        }
        transfer.setStatus(TRANSFER_ACCEPTED);
        file.setStatus(FILE_ISSUED);
        file.setIssuedTo(transfer.getToUser());
        fileDetailRepository.save(file);
        FileTransfer saved = fileTransferRepository.save(transfer);
        recordHistory(file, null, transfer.getToUser(), LocalDate.now(), acceptedBy, HISTORY_TRANSFERRED);
        return saved;
    }

    @Override
    @Transactional
    public FileTransfer declineTransfer(Long id, String declinedBy) {
        FileTransfer transfer = findTransfer(id);
        if (!TRANSFER_PENDING.equals(transfer.getStatus())) {
            throw new InvalidRequestException("Transfer " + id + " is not PENDING");
        }
        transfer.setStatus(TRANSFER_DECLINED);
        FileTransfer saved = fileTransferRepository.save(transfer);
        FileDetail file = transfer.getFileDetail();
        if (file != null) {
            recordHistory(file, null, transfer.getFromUser(), LocalDate.now(), declinedBy, HISTORY_DECLINED_TRANSFER);
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileHistory> findByFileHistory(Long fileId) {
        findFileById(fileId);
        return fileHistoryRepository.findByFileDetailIdOrderByIdDesc(fileId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> dashboard() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("availableFiles", fileDetailRepository.countByStatus(FILE_AVAILABLE));
        counts.put("issuedFiles", fileDetailRepository.countByStatus(FILE_ISSUED));
        counts.put("pendingRequests", fileRequestRepository.countByStatus(REQUEST_PENDING));
        counts.put("pendingTransfers", fileTransferRepository.countByStatus(TRANSFER_PENDING));
        return counts;
    }

    private FileRequest findRequest(Long requestId) {
        return fileRequestRepository.findById(requestId)
                .orElseThrow(() -> new RecordNotFoundException("File request not found: " + requestId));
    }

    private FileTransfer findTransfer(Long id) {
        return fileTransferRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("File transfer not found: " + id));
    }

    private FileDetail resolveRequestFile(FileRequest request) {
        FileDetail file = request.getFileDetail();
        if (file == null && request.getSerialNo() != null) {
            file = fileDetailRepository.findBySerialNoIgnoreCase(request.getSerialNo()).orElse(null);
        }
        if (file == null) {
            throw new RecordNotFoundException("No registered file matches request " + request.getId());
        }
        return file;
    }

    private void recordHistory(FileDetail file, FileRequest request, Long borrowedBy,
                               LocalDate dateBorrowed, String issuedBy, String type) {
        FileHistory history = new FileHistory();
        history.setFileDetail(file);
        history.setFileRequest(request);
        history.setBorrowedBy(borrowedBy);
        history.setDateBorrowed(dateBorrowed);
        history.setIssuedBy(trimToNull(issuedBy));
        history.setType(type);
        fileHistoryRepository.save(history);
    }

    private String requireText(String value, String message) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new InvalidRequestException(message);
        }
        return trimmed;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
