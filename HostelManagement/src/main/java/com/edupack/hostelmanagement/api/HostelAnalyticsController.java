package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Repositories.HostelDetailRepository;
import com.edupack.hostelmanagement.Repositories.HostelHistoryRepository;
import com.edupack.hostelmanagement.Repositories.HostelRequestRepository;
import com.edupack.hostelmanagement.Repositories.HostelRoomRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Tag(name = "Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelAnalyticsController {

    private final HostelDetailRepository hostelDetailRepository;
    private final HostelRoomRepository hostelRoomRepository;
    private final HostelRequestRepository hostelRequestRepository;
    private final HostelHistoryRepository hostelHistoryRepository;

    public HostelAnalyticsController(HostelDetailRepository hostelDetailRepository,
                                     HostelRoomRepository hostelRoomRepository,
                                     HostelRequestRepository hostelRequestRepository,
                                     HostelHistoryRepository hostelHistoryRepository) {
        this.hostelDetailRepository = hostelDetailRepository;
        this.hostelRoomRepository = hostelRoomRepository;
        this.hostelRequestRepository = hostelRequestRepository;
        this.hostelHistoryRepository = hostelHistoryRepository;
    }

    @GetMapping("/analytics")
    @Operation(summary = "Hostel occupancy and request dashboard metrics")
    public Map<String, Long> analytics() {
        Map<String, Long> metrics = new LinkedHashMap<>();
        metrics.put("totalHostels", hostelDetailRepository.countByDeletedFalse());
        metrics.put("totalRooms", hostelRoomRepository.countByDeletedFalse());
        metrics.put("availableRooms", hostelRoomRepository.countByDeletedFalseAndAvailabilityTrue());
        metrics.put("occupiedRooms", hostelRoomRepository.countByDeletedFalseAndAvailabilityFalse());
        metrics.put("totalRequests", hostelRequestRepository.countByDeletedFalse());
        metrics.put("pendingRequests", hostelRequestRepository
                .countByDeletedFalseAndStatus(HostelRequestStatus.PENDING));
        metrics.put("totalAllocations", hostelHistoryRepository.countByDeletedFalse());
        return metrics;
    }
}
