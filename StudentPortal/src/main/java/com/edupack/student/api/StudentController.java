//package com.edupack.student.api;
//
//import com.edupack.admission.services.AdmissionStudentNextOfKeenService;
//import com.edupack.student.services.StudentService;
//import com.edupack.admission.services.commands.CreateStudentCommand;
//import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
//import com.edupack.admission.Models.AdmissionStudent;
//import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.web.bind.annotation.*;
//
///**
// * @author knowhow
// * @Project IntelliJ IDEA
// * @Package com.edupack.financial.ApiController
// * @Date 12/11/2022
// */
//
//@RestController
//@Api(tags = "Student Portal Management")
//@RequestMapping("/v1/student-portal-management")
//public class StudentController {
//    /* Created by knowhow on 12/11/2022 */
//
//    private final StudentService studentService;
//    private final AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService;
////    private final FeesManagementService feesManagementService;
//
//    public StudentController(StudentService studentService,
//                             AdmissionStudentNextOfKeenService admissionStudentNextOfKeenService/*FeesManagementService feesManagementService*/) {
//        this.studentService = studentService;
//        this.admissionStudentNextOfKeenService = admissionStudentNextOfKeenService;
////        this.feesManagementService = feesManagementService;
//    }
//
//    @GetMapping("/v1/student-profile/{studentId}")
//    @ApiOperation("Get Student  profile Data")
//    public AdmissionStudent getStudent(@PathVariable long studentId) {
//            return studentService.findById(studentId);
//    }
//
//    @PutMapping("/v1/student-update-profile/{studentId}")
//    @ApiOperation("Update  student Account")
//    public AdmissionStudent update(@RequestBody CreateStudentCommand updateAdmissionStudentContext, @PathVariable long studentId) {
//        updateAdmissionStudentContext.setId(studentId);
//        return studentService.update(updateAdmissionStudentContext);
//    }
//
//    @PutMapping("/v1/student-remove-next-of-keen/{nextOfKeenId}")
//    @ApiOperation("Update  student Account ")
//    public void removeNextOfKeen(@PathVariable long nextOfKeenId) {
//        admissionStudentNextOfKeenService.delete(nextOfKeenId);
//    }
//
//    @PostMapping("/v1/student-create-next-of-keen")
//    @ApiOperation("Create student Next of keen")
//    public AdmissionStudentNextOfKeen createStudentNextOfKeen(@RequestBody CreateStudentNextOfKeen createStudentNextOfKeen) {
//        return admissionStudentNextOfKeenService.create(createStudentNextOfKeen);
//    }
//
//    @PutMapping("/v1/student-update-next-of-keen/{nextOfKeenId}")
//    @ApiOperation("Update  student Account")
//    public AdmissionStudentNextOfKeen update(@RequestBody CreateStudentNextOfKeen updateAdmissionStudentNextOfKeenContext,
//                                             @PathVariable long nextOfKeenId) {
//        updateAdmissionStudentNextOfKeenContext.setId(nextOfKeenId);
//        return admissionStudentNextOfKeenService.update(updateAdmissionStudentNextOfKeenContext);
//    }
//}
//