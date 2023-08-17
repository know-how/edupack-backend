package com.edupack.hostelmanagement.api;

import com.edupack.hostelmanagement.Models.HostelRoom;
import com.edupack.hostelmanagement.services.HostelRoomService;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoom;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.api
 * @Date 28/7/2023
 */
@RestController
@Api("Hostel Management")
@RequestMapping("/v1/hostel")
public class HostelRoomController {
    /* Created by knowhow on 28/7/2023 */

    private final HostelRoomService hostelRoomService;

    public HostelRoomController(HostelRoomService hostelRoomService) {
        this.hostelRoomService = hostelRoomService;
    }


    @PostMapping("/create-hostel-room-record")
    @ApiOperation("Create hostel Room record")
    public HostelRoom createHostelRoom(@RequestBody CreateHostelRoom createHostelRoom) {
        return hostelRoomService.create(createHostelRoom);
    }

    @PutMapping("/update-hostel-room/{roomId}")
    @ApiOperation("Update hostel Room")
    public HostelRoom updateHostelRoom(@RequestBody CreateHostelRoom updateHostelRoom, @PathVariable long roomId) {
        updateHostelRoom.setId(roomId);
        return hostelRoomService.update(updateHostelRoom);
    }

    @GetMapping("/all-hostel-room")
    @ApiOperation("Get all hostel Room")
    public Collection<HostelRoom> getAllHostelRoom (){

        return hostelRoomService.findAll();
    }

    @DeleteMapping("/delete-hostel-room/{roomId}")
    @ApiOperation("Permanently Delete hostel Room")
    public HostelRoom delete(@PathVariable long roomId) {
        hostelRoomService.delete(roomId);
        return null;
    }

    @DeleteMapping("/soft-delete-hostel-room/{roomId}")
    @ApiOperation("Delete hostel Room")
    public HostelRoom softDelete(@PathVariable long roomId) {
        hostelRoomService.pseudoDelete(roomId);
        return null;
    }
}
 