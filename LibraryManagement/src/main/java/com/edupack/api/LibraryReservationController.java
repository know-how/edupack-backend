package com.edupack.api;

import com.edupack.library.Models.LibraryReservation;
import com.edupack.library.services.LibraryReservationService;
import com.edupack.library.services.commands.CreateLibraryReservation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.api
 * @DATE : 06/21/2025
 */
@RestController
@Tag(name = "Library Management")
@RequestMapping("/v1/library")
public class LibraryReservationController {
    private final LibraryReservationService libraryReservationServiceService;

    public LibraryReservationController(LibraryReservationService libraryReservationService) {
        this.libraryReservationServiceService = libraryReservationService;
    }

    @PostMapping("/create-library-reservation")
    @Operation(summary = "Create library reservation")
    public LibraryReservation createLeaveApplication(@RequestBody CreateLibraryReservation createLibraryReservation) {
        return libraryReservationServiceService.create(createLibraryReservation);
    }
    @PutMapping("/update-library-reservation/{libraryReservationId}")
    @Operation(summary = "Update LibraryReservation")
    public LibraryReservation updatePayroll(@RequestBody CreateLibraryReservation updateLibraryReservation, @PathVariable Long libraryReservationId) {
        updateLibraryReservation.setId(libraryReservationId);
        return libraryReservationServiceService.update(updateLibraryReservation);
    }

    @GetMapping("/all-library-reservation")
    @Operation(summary = "Get All library reservations Type")
    public Collection<LibraryReservation> getAllLeaveTypes() {
        return  libraryReservationServiceService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-library-reservations-pageable")
    @Operation(summary = "Get All Library Reservations Pageable")
    public Page<LibraryReservation> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  libraryReservationServiceService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Reservation")
    @GetMapping("/activate-library-reservation/{libraryReservationId}/{status}")
    public LibraryReservation activatePayroll(
            @PathVariable("libraryReservationId") Long libraryReservationId,
            @PathVariable("status") boolean status) {
        return libraryReservationServiceService.activateOrDeactivate(libraryReservationId, status);
    }

    @GetMapping("/get-library-reservation-by-id/{libraryReservationId}")
    @Operation(summary = "Get LibraryReservation by id")
    public LibraryReservation getLeaveType(@PathVariable Long libraryReservationId) {
        return libraryReservationServiceService.findById(libraryReservationId);
    }

    @DeleteMapping("/delete-library-reservation/{libraryReservationId}")
    @Operation(summary = "Delete library resrvation by id")
    public void delete(@PathVariable Long libraryReservationId){
        libraryReservationServiceService.delete(libraryReservationId);
    }
}
