package com.edupack.api;

import com.edupack.library.Models.LibraryFine;
import com.edupack.library.services.LibraryFineService;
import com.edupack.library.services.commands.CreateLibraryFine;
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
public class LibraryFineController {
    private final LibraryFineService libraryFineService;

    public LibraryFineController(LibraryFineService libraryFineService) {
        this.libraryFineService = libraryFineService;
    }

    @PostMapping("/create-library-fine")
    @Operation(summary = "Create library fine")
    public LibraryFine createLeaveApplication(@RequestBody CreateLibraryFine createLibraryFine) {
        return libraryFineService.create(createLibraryFine);
    }
    @PutMapping("/update-library-fine/{fineId}")
    @Operation(summary = "Update LibraryFine")
    public LibraryFine updatePayroll(@RequestBody CreateLibraryFine updateLibraryReservation, @PathVariable Long fineId) {
        updateLibraryReservation.setId(fineId);
        return libraryFineService.update(updateLibraryReservation);
    }

    @GetMapping("/all-library-fine")
    @Operation(summary = "Get All library fines Type")
    public Collection<LibraryFine> getAllLeaveTypes() {
        return  libraryFineService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-library-fines-pageable")
    @Operation(summary = "Get All Library fine Pageable")
    public Page<LibraryFine> getAllPageableTypes(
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
        return  libraryFineService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Fine")
    @GetMapping("/activate-library-fine/{fineId}/{status}")
    public LibraryFine activatePayroll(
            @PathVariable("fineId") Long fineId,
            @PathVariable("status") boolean status) {
        return libraryFineService.activateOrDeactivate(fineId, status);
    }

    @GetMapping("/get-library-fine-by-id/{fineId}")
    @Operation(summary = "Get LibraryFine by id")
    public LibraryFine getLeaveType(@PathVariable Long fineId) {
        return libraryFineService.findById(fineId);
    }

    @DeleteMapping("/delete-library-fine/{fineId}")
    @Operation(summary = "Delete library resrvation by id")
    public void delete(@PathVariable Long fineId){
        libraryFineService.delete(fineId);
    }
}

