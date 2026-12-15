package com.edupack.hostelmanagement.services.serviceImpl;

import com.edupack.admission.services.AdmissionStudentService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Models.HostelHistory;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.Models.HostelRoom;
import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import com.edupack.hostelmanagement.Repositories.HostelHistoryRepository;
import com.edupack.hostelmanagement.Repositories.HostelRequestRepository;
import com.edupack.hostelmanagement.Repositories.HostelRoomRepository;
import com.edupack.hostelmanagement.services.HostelDetailsService;
import com.edupack.hostelmanagement.services.HostelRequestService;
import com.edupack.hostelmanagement.services.HostelRoomCategoryService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class HostelRequestServiceImpl extends DomainServiceImpl<HostelRequest, CreateHostelRequest, CreateHostelRequest>
        implements HostelRequestService {

    private static final List<HostelRequestStatus> OPEN_STATUSES =
            List.of(HostelRequestStatus.PENDING, HostelRequestStatus.APPROVED);

    private final HostelRequestRepository hostelRequestRepository;
    private final HostelDetailsService hostelDetailsService;
    private final AdmissionStudentService admissionStudentService;
    private final HostelRoomCategoryService hostelRoomCategoryService;
    private final HostelRoomRepository hostelRoomRepository;
    private final HostelHistoryRepository hostelHistoryRepository;

    public HostelRequestServiceImpl(HostelRequestRepository hostelRequestRepository,
                                    HostelDetailsService hostelDetailsService,
                                    AdmissionStudentService admissionStudentService,
                                    HostelRoomCategoryService hostelRoomCategoryService,
                                    HostelRoomRepository hostelRoomRepository,
                                    HostelHistoryRepository hostelHistoryRepository) {
        super(hostelRequestRepository);
        this.hostelRequestRepository = hostelRequestRepository;
        this.hostelDetailsService = hostelDetailsService;
        this.admissionStudentService = admissionStudentService;
        this.hostelRoomCategoryService = hostelRoomCategoryService;
        this.hostelRoomRepository = hostelRoomRepository;
        this.hostelHistoryRepository = hostelHistoryRepository;
    }

    @Override
    public HostelRequest create(CreateHostelRequest createHostelRequest) {
        try {
            val student = admissionStudentService.findById(createHostelRequest.getStudent());
            val hostel = hostelDetailsService.findById(createHostelRequest.getHostel());

            if (hostelRequestRepository.existsByStudentAndStatusIn(student, OPEN_STATUSES)) {
                throw new InvalidRequestException("You already have an open hostel request.");
            }

            HostelRequest request = HostelRequest.fromCommand(createHostelRequest);
            request.setStudent(student);
            request.setHostel(hostel);
            if (createHostelRequest.getPreferredCategory() != null) {
                HostelRoomCategory category = hostelRoomCategoryService
                        .findById(createHostelRequest.getPreferredCategory());
                request.setPreferredCategory(category);
            }
            request.setStatus(HostelRequestStatus.PENDING);
            request.setAdminNotes(createHostelRequest.getAdminNotes());
            request.setIs_completed(false);
            return hostelRequestRepository.save(request);
        } catch (InvalidRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("### Error creating hostel request", ex);
            throw new InvalidRequestException("Error creating record " + ex.getMessage());
        }
    }

    @Override
    public HostelRequest update(CreateHostelRequest updateHostelRequest) {
        try {
            val request = findById(updateHostelRequest.getId());
            request.update(updateHostelRequest);

            if (updateHostelRequest.getStudent() != null) {
                request.setStudent(admissionStudentService.findById(updateHostelRequest.getStudent()));
            }
            if (updateHostelRequest.getHostel() != null) {
                request.setHostel(hostelDetailsService.findById(updateHostelRequest.getHostel()));
            }
            if (updateHostelRequest.getPreferredCategory() != null) {
                request.setPreferredCategory(
                        hostelRoomCategoryService.findById(updateHostelRequest.getPreferredCategory()));
            }
            if (updateHostelRequest.getAdminNotes() != null) {
                request.setAdminNotes(updateHostelRequest.getAdminNotes());
            }
            return hostelRequestRepository.save(request);
        } catch (InvalidRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("### Error updating hostel request", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    public HostelRequest updateStatus(long id, HostelRequestStatus status, String adminNotes) {
        HostelRequest request = findById(id);
        request.setStatus(status == null ? HostelRequestStatus.PENDING : status);
        request.setAdminNotes(adminNotes);
        request.setIs_completed(request.getStatus() == HostelRequestStatus.ALLOCATED
                || request.getStatus() == HostelRequestStatus.CANCELLED);
        return hostelRequestRepository.save(request);
    }

    @Override
    @Transactional
    public HostelRequest allocate(long id, long roomId, LocalDate checkInDate, LocalDate checkOutDate,
                                  String adminNotes) {
        HostelRequest request = findById(id);
        HostelRoom room = hostelRoomRepository.findById(roomId)
                .orElseThrow(() -> new InvalidRequestException("Hostel room was not found"));

        if (Boolean.FALSE.equals(room.getAvailability())) {
            throw new InvalidRequestException("This room is already occupied.");
        }

        LocalDate checkIn = checkInDate != null ? checkInDate : LocalDate.now();
        LocalDate checkOut = checkOutDate != null ? checkOutDate : checkIn.plusMonths(6);

        room.setAvailability(false);
        hostelRoomRepository.save(room);

        HostelHistory history = new HostelHistory();
        history.setRoom(room);
        history.setStudent(request.getStudent());
        history.setCheckInDate(checkIn);
        history.setCheckOutDate(checkOut);
        hostelHistoryRepository.save(history);

        request.setAllocatedRoom(room);
        request.setStatus(HostelRequestStatus.ALLOCATED);
        request.setIs_completed(true);
        request.setAdminNotes(adminNotes);
        return hostelRequestRepository.save(request);
    }

    @Override
    protected Class<HostelRequest> getEntityClass() {
        return HostelRequest.class;
    }
}
