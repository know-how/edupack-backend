package com.edupack.hostelmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.hostelmanagement.Models.Enums.RoomCondition;
import com.edupack.hostelmanagement.services.commands.CreateHostelRoom;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class HostelRoom extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true)
    private String roomNumber;

    private Integer capacity;

    private Boolean availability;

    private Double price;

    @OneToOne
    private HostelDetail hostel;

    @Enumerated(EnumType.STRING)
    private RoomCondition condition;

    @OneToOne
    private HostelRoomCategory category;

    public static HostelRoom fromCommand(CreateHostelRoom createHostelRoom){
        if(createHostelRoom == null){
            return null;
        }

        HostelRoom hostelRoom = new HostelRoom();
        hostelRoom.update(createHostelRoom);
        return hostelRoom;
    }

    public void update(CreateHostelRoom updateRoom){
        this.setRoomNumber(updateRoom.getRoomNumber());
        this.setAvailability(updateRoom.getAvailability());
        this.setCapacity(updateRoom.getCapacity());
        this.setPrice(updateRoom.getPrice());
        this.setCondition(updateRoom.getCondition());
    }
}
 