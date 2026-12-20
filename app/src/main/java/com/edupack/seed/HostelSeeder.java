package com.edupack.seed;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Models.Enums.RoomCondition;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Models.HostelRequest;
import com.edupack.hostelmanagement.Models.HostelRoom;
import com.edupack.hostelmanagement.Models.HostelRoomCategory;
import com.edupack.hostelmanagement.Repositories.HostelDetailRepository;
import com.edupack.hostelmanagement.Repositories.HostelRequestRepository;
import com.edupack.hostelmanagement.Repositories.HostelRoomCategoryRepository;
import com.edupack.hostelmanagement.Repositories.HostelRoomRepository;
import com.edupack.hostelmanagement.services.HostelRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class HostelSeeder {

    private final SeedContext context;
    private final HostelDetailRepository hostelDetailRepository;
    private final HostelRoomCategoryRepository categoryRepository;
    private final HostelRoomRepository roomRepository;
    private final HostelRequestRepository requestRepository;
    private final HostelRequestService requestService;

    public void seed() {
        List<HostelRoomCategory> categories = categoryRepository.findByDeletedFalseOrderByCategoryAsc();
        HostelRoomCategory single = categories.stream().filter(c -> "Single".equalsIgnoreCase(c.getCategory()))
                .findFirst().orElseGet(() -> ensureCategory("Single", "Single-occupancy room"));
        HostelRoomCategory doubleRoom = categories.stream().filter(c -> "Double".equalsIgnoreCase(c.getCategory()))
                .findFirst().orElseGet(() -> ensureCategory("Double", "Two-occupancy room"));

        HostelDetail mainHostel = ensureHostel("Main Campus Residence", "Main Campus, Harare", "Warden Rudo Ncube", 4);
        HostelDetail cityHostel = ensureHostel("City Campus Residence", "City Campus, Harare", "Warden Tapiwa Zhou", 2);

        List<HostelRoom> rooms = new ArrayList<>();
        rooms.add(ensureRoom("MC-A101", 2, 180.0, mainHostel, single));
        rooms.add(ensureRoom("MC-A102", 2, 180.0, mainHostel, single));
        rooms.add(ensureRoom("MC-B201", 2, 140.0, mainHostel, doubleRoom));
        rooms.add(ensureRoom("MC-B202", 2, 140.0, mainHostel, doubleRoom));
        rooms.add(ensureRoom("CC-A101", 2, 160.0, cityHostel, single));
        rooms.add(ensureRoom("CC-B201", 2, 130.0, cityHostel, doubleRoom));

        List<AdmissionStudent> students = context.getAdmittedStudents();
        for (int i = 0; i < 4 && i < students.size(); i++) {
            AdmissionStudent student = students.get(i);
            HostelDetail hostel = i < 3 ? mainHostel : cityHostel;
            HostelRequest request = new HostelRequest();
            request.setRequestType("ACCOMMODATION");
            request.setDescription("Hostel accommodation application for " + student.getFirstname() + " " + student.getLastname());
            request.setIs_completed(false);
            request.setStatus(HostelRequestStatus.PENDING);
            request.setStudent(student);
            request.setHostel(hostel);
            request.setPreferredCategory(i % 2 == 0 ? single : doubleRoom);
            request.setPreferredCheckInDate(LocalDate.now().plusDays(7));
            request.setPreferredCheckOutDate(LocalDate.now().plusMonths(6));
            request.setAdminNotes("Seeded application");
            request = requestRepository.save(request);
            if (i < 3) {
                requestService.allocate(request.getId(), rooms.get(i).getId(),
                        LocalDate.now().plusDays(7), LocalDate.now().plusMonths(6), "Allocated to " + rooms.get(i).getRoomNumber());
            }
        }
        if (students.size() > 4) {
            AdmissionStudent student = students.get(4);
            HostelRequest pending = new HostelRequest();
            pending.setRequestType("ACCOMMODATION");
            pending.setDescription("Hostel accommodation application pending review");
            pending.setIs_completed(false);
            pending.setStatus(HostelRequestStatus.PENDING);
            pending.setStudent(student);
            pending.setHostel(cityHostel);
            pending.setPreferredCategory(single);
            pending.setPreferredCheckInDate(LocalDate.now().plusDays(10));
            pending.setPreferredCheckOutDate(LocalDate.now().plusMonths(6));
            pending.setAdminNotes("Awaiting room availability");
            requestRepository.save(pending);
        }
        if (students.size() > 5) {
            AdmissionStudent student = students.get(5);
            HostelRequest rejected = new HostelRequest();
            rejected.setRequestType("ACCOMMODATION");
            rejected.setDescription("Hostel accommodation application (rejected)");
            rejected.setIs_completed(false);
            rejected.setStatus(HostelRequestStatus.PENDING);
            rejected.setStudent(student);
            rejected.setHostel(mainHostel);
            rejected.setPreferredCategory(doubleRoom);
            rejected.setPreferredCheckInDate(LocalDate.now().plusDays(10));
            rejected.setPreferredCheckOutDate(LocalDate.now().plusMonths(6));
            rejected = requestRepository.save(rejected);
            requestService.updateStatus(rejected.getId(), HostelRequestStatus.REJECTED, "No capacity for requested intake");
        }
        log.info("[demo-seed] Hostel: {} rooms, {} requests", rooms.size(), requestRepository.countByDeletedFalse());
    }

    private HostelRoomCategory ensureCategory(String category, String description) {
        HostelRoomCategory created = new HostelRoomCategory();
        created.setCategory(category);
        created.setDescription(description);
        return categoryRepository.save(created);
    }

    private HostelDetail ensureHostel(String name, String address, String warden, int totalRooms) {
        return hostelDetailRepository.findAll().stream()
                .filter(h -> !h.isDeleted() && name.equalsIgnoreCase(h.getName()))
                .findFirst()
                .orElseGet(() -> {
                    HostelDetail hostel = new HostelDetail();
                    hostel.setName(name);
                    hostel.setAddress(address);
                    hostel.setWardenName(warden);
                    hostel.setTotalRooms(totalRooms);
                    return hostelDetailRepository.save(hostel);
                });
    }

    private HostelRoom ensureRoom(String number, int capacity, double price, HostelDetail hostel, HostelRoomCategory category) {
        return roomRepository.findByDeletedFalseOrderByRoomNumberAsc().stream()
                .filter(r -> number.equalsIgnoreCase(r.getRoomNumber()))
                .findFirst()
                .orElseGet(() -> {
                    HostelRoom room = new HostelRoom();
                    room.setRoomNumber(number);
                    room.setCapacity(capacity);
                    room.setAvailability(true);
                    room.setPrice(price);
                    room.setHostel(hostel);
                    room.setCategory(category);
                    room.setCondition(RoomCondition.CLEAN);
                    return roomRepository.save(room);
                });
    }
}
