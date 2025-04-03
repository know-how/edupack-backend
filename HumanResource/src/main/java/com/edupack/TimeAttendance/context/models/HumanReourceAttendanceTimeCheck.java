//package com.edupack.TimeAttendance.context.models;
//
//import com.edupack.TimeAttendance.context.services.comands.CreateAttendanceTimeCheck;
//import com.edupack.commons.jpa.Models.BaseEntity;
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.util.Date;
//
///**
// * @Author : Knowleldge Kwaramba
// * @Project : edupack-backend
// * @Package : com.edupack.TimeAttendance.context.models
// * @DATE : 01/25/2025
// */
//@Entity
//@Setter
//@Getter
//public class HumanReourceAttendanceTimeCheck extends BaseEntity {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private LocalDate attendanceTime;
//
//    private LocalDate departTime;
//
//    private String deviceUsed;
//
//    public static HumanReourceAttendanceTimeCheck fromCommand(CreateAttendanceTimeCheck createAttendanceTimeCheck) {
//        if (createAttendanceTimeCheck == null) {
//            return null;
//        }
//        HumanReourceAttendanceTimeCheck humanReourceAttendanceTimeCheck = new HumanReourceAttendanceTimeCheck();
//        humanReourceAttendanceTimeCheck.update(createAttendanceTimeCheck);
//        return humanReourceAttendanceTimeCheck;
//    }
//
//    public void update(CreateAttendanceTimeCheck createAttendanceTimeCheck){
//        this.setAttendanceTime(createAttendanceTimeCheck.getAttendanceTimeCheck());
//        this.setDepartTime(createAttendanceTimeCheck.getDepartTime());
//        this.setDeviceUsed(createAttendanceTimeCheck.getDeviceUsed());
//    }
//
//}
