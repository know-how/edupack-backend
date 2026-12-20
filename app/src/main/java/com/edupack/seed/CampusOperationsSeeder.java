package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDependant;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDocument;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeDependantRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeDocumentRepository;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.Models.HumanResourceLeaveBalance;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApplicationRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveBalanceRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.enums.Gender;
import com.edupack.enums.LeaveStatus;
import com.edupack.fleetmanagement.Model.CurrentVehicleLicense;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import com.edupack.fleetmanagement.Model.VehicleDriver;
import com.edupack.fleetmanagement.Model.VehicleManagerDetail;
import com.edupack.fleetmanagement.Model.VehicleRequest;
import com.edupack.fleetmanagement.Repositories.CurrentVehicleLicenseRepository;
import com.edupack.fleetmanagement.Repositories.VehicleDailyLogRepository;
import com.edupack.fleetmanagement.Repositories.VehicleDriverRepository;
import com.edupack.fleetmanagement.Repositories.VehicleManagerDetailRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRequestRepository;
import com.edupack.hostelmanagement.Models.HostelAmenity;
import com.edupack.hostelmanagement.Models.HostelComment;
import com.edupack.hostelmanagement.Models.HostelDetail;
import com.edupack.hostelmanagement.Models.HostelMaintenance;
import com.edupack.hostelmanagement.Repositories.HostelAmenityRepository;
import com.edupack.hostelmanagement.Repositories.HostelCommentRepository;
import com.edupack.hostelmanagement.Repositories.HostelDetailRepository;
import com.edupack.hostelmanagement.Repositories.HostelMaintenanceRepository;
import com.edupack.library.Models.LibraryBook;
import com.edupack.library.Models.LibraryBookReview;
import com.edupack.library.Repositories.LibraryBookRepository;
import com.edupack.library.Repositories.LibraryBookReviewRepository;
import com.edupack.propertymanagement.Model.PropertyConnection;
import com.edupack.propertymanagement.Model.PropertyDependant;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Model.PropertyDisconnection;
import com.edupack.propertymanagement.Model.PropertyDocument;
import com.edupack.propertymanagement.Model.PropertyServiceType;
import com.edupack.propertymanagement.Repositories.PropertyConnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDependantRepository;
import com.edupack.propertymanagement.Repositories.PropertyDetailRepository;
import com.edupack.propertymanagement.Repositories.PropertyDisconnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDocumentRepository;
import com.edupack.propertymanagement.Repositories.PropertyServiceTypeRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CampusOperationsSeeder {

    private final VehicleRepository vehicleRepository;
    private final VehicleDriverRepository driverRepository;
    private final VehicleManagerDetailRepository managerDetailRepository;
    private final CurrentVehicleLicenseRepository licenseRepository;
    private final VehicleRequestRepository vehicleRequestRepository;
    private final VehicleDailyLogRepository dailyLogRepository;
    private final PropertyDetailRepository propertyDetailRepository;
    private final PropertyServiceTypeRepository serviceTypeRepository;
    private final PropertyDependantRepository propertyDependantRepository;
    private final PropertyDocumentRepository propertyDocumentRepository;
    private final PropertyDisconnectionRepository disconnectionRepository;
    private final PropertyConnectionRepository connectionRepository;
    private final HostelDetailRepository hostelDetailRepository;
    private final HostelAmenityRepository amenityRepository;
    private final HostelCommentRepository commentRepository;
    private final HostelMaintenanceRepository maintenanceRepository;
    private final AdmissionStudentRepository studentRepository;
    private final LibraryBookRepository bookRepository;
    private final LibraryBookReviewRepository bookReviewRepository;
    private final UserRepository userRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceEmployeeDependantRepository dependantRepository;
    private final HumanResourceEmployeeDocumentRepository employeeDocumentRepository;
    private final HumanResourceLeaveTypeRepository leaveTypeRepository;
    private final HumanResourceLeaveBalanceRepository leaveBalanceRepository;
    private final HumanResourceLeaveApplicationRepository leaveApplicationRepository;

    public void seed() {
        seedFleet();
        seedProperty();
        seedHostel();
        seedLibraryReviews();
        seedHrExtras();
        log.info("[demo-seed] Campus operations: fleet extras, property extras, hostel extras, library reviews, HR dependants/documents/leave");
    }

    private void seedFleet() {
        List<Vehicle> vehicles = vehicleRepository.findByStatusAndDeletedFalse("AVAILABLE");
        if (vehicles.isEmpty()) {
            vehicles = vehicleRepository.findAll();
        }
        if (driverRepository.count() == 0) {
            String[][] drivers = {
                    {"Tatenda Driver", "CLASS_2", "DL-2026-001"},
                    {"Kudzai Driver", "CLASS_2", "DL-2026-002"},
                    {"Simba Driver", "CLASS_4", "DL-2026-003"}
            };
            for (String[] d : drivers) {
                VehicleDriver driver = new VehicleDriver();
                driver.setName(d[0]);
                driver.setLicenseClass(d[1]);
                driver.setLicenseNumber(d[2]);
                driver.setLicenseCopyUrl("/seed/docs/fleet/" + d[2] + ".pdf");
                driverRepository.save(driver);
            }
        }
        if (managerDetailRepository.count() == 0) {
            VehicleManagerDetail manager = new VehicleManagerDetail();
            manager.setName("Tapiwa Zhou");
            manager.setEmail("ops.manager@edupack.local");
            manager.setPhoneNumber("0771000104");
            managerDetailRepository.save(manager);
        }
        if (!vehicles.isEmpty() && licenseRepository.count() == 0) {
            for (int i = 0; i < vehicles.size(); i++) {
                CurrentVehicleLicense license = new CurrentVehicleLicense();
                license.setVehicle(vehicles.get(i));
                license.setLicenseType(i % 2 == 0 ? "ROAD_TAX" : "INSURANCE");
                license.setValidFrom(LocalDate.now().minusMonths(2));
                license.setValidUntil(LocalDate.now().plusMonths(10));
                licenseRepository.save(license);
            }
        }
        if (!vehicles.isEmpty() && vehicleRequestRepository.count() == 0) {
            String[] statuses = {"REQUESTED", "APPROVED", "COMPLETED"};
            for (int i = 0; i < Math.min(3, vehicles.size()); i++) {
                VehicleRequest request = new VehicleRequest();
                request.setRequestReference("VR-2026-" + String.format("%03d", i + 1));
                request.setRequestedBy(i == 0 ? "Registrar" : (i == 1 ? "Finance Manager" : "Academic Dean"));
                request.setDepartment(i == 0 ? "Registry" : (i == 1 ? "Finance" : "Academic Affairs"));
                request.setPurpose(i == 0 ? "Official errand to Ministry of Higher Education" : "Field data collection and campus supplies");
                request.setDestination(i == 1 ? "City Campus" : "Harare CBD");
                request.setPassengerCount(i + 1);
                request.setDateNeeded(LocalDate.now().plusDays(i + 1));
                request.setReturnDate(LocalDate.now().plusDays(i + 2));
                request.setStatus(statuses[i]);
                request.setVehicle(i == 2 ? vehicles.get(i) : null);
                request.setDriverName(i == 2 ? "Simba Driver" : null);
                if (!statuses[i].equals("REQUESTED")) {
                    request.setApprovedBy("Tapiwa Zhou");
                    request.setApprovalDate(LocalDate.now().minusDays(1));
                    request.setApprovalComment("Approved for official use");
                    request.setTripStartOdometer(i == 2 ? 1250.0 : null);
                    request.setTripEndOdometer(i == 2 ? 1310.0 : null);
                }
                request = vehicleRequestRepository.save(request);
                if (i == 2) {
                    VehicleDailyLog logEntry = new VehicleDailyLog();
                    logEntry.setLogDate(LocalDate.now().minusDays(1));
                    logEntry.setVehicle(vehicles.get(i));
                    logEntry.setDriverName("Simba Driver");
                    logEntry.setStartOdometer(1250.0);
                    logEntry.setEndOdometer(1310.0);
                    logEntry.setDistanceTravelled(60.0);
                    logEntry.setFuelLitres(8.5);
                    logEntry.setFuelCost(new BigDecimal("14.50"));
                    logEntry.setTripPurpose("Official errand to Ministry of Higher Education");
                    logEntry.setRequest(request);
                    dailyLogRepository.save(logEntry);
                }
            }
        }
    }

    private void seedProperty() {
        List<PropertyDetail> properties = propertyDetailRepository.findAll();
        if (serviceTypeRepository.count() == 0) {
            for (String name : new String[]{"Water", "Electricity", "Sewerage", "Refuse Collection"}) {
                PropertyServiceType type = new PropertyServiceType();
                type.setName(name);
                serviceTypeRepository.save(type);
            }
        }
        if (!properties.isEmpty() && propertyDependantRepository.count() == 0) {
            int i = 0;
            for (PropertyDetail property : properties) {
                PropertyDependant dependant = new PropertyDependant();
                dependant.setProperty(property);
                dependant.setFullName(i % 2 == 0 ? "Caretaker " + (i + 1) : "Facilities Officer " + (i + 1));
                dependant.setGender(i % 2 == 0 ? "MALE" : "FEMALE");
                dependant.setNationalId("63-" + String.format("%06d", 300000 + i) + "-A-01");
                dependant.setRelationship(i % 2 == 0 ? "Caretaker" : "Occupant");
                propertyDependantRepository.save(dependant);
                i++;
            }
        }
        if (!properties.isEmpty() && propertyDocumentRepository.count() == 0) {
            int i = 0;
            for (PropertyDetail property : properties) {
                PropertyDocument doc = new PropertyDocument();
                doc.setProperty(property);
                doc.setName("Title Deed / Ownership Certificate");
                doc.setDescription("Registered ownership document for property " + property.getAccountNumber());
                doc.setPath("/seed/docs/property/" + property.getAccountNumber() + "-title.pdf");
                propertyDocumentRepository.save(doc);
                i++;
            }
        }
        if (!properties.isEmpty() && disconnectionRepository.count() == 0) {
            PropertyDetail property = properties.get(0);
            PropertyDisconnection disconnection = new PropertyDisconnection();
            disconnection.setProperty(property);
            disconnection.setDisconnectionDate(LocalDate.now().minusDays(10));
            disconnection.setReason("Scheduled water maintenance");
            disconnection.setServiceType("Water");
            disconnection.setReconnectionCondition("After pressure testing and clearance by facilities");
            disconnection.setAuthorisedBy("Facilities Manager");
            disconnection.setStatus("ACTIVE");
            disconnection.setEnteredBy("ops.manager@edupack.local");
            disconnection = disconnectionRepository.save(disconnection);

            PropertyConnection connection = new PropertyConnection();
            connection.setDisconnection(disconnection);
            connection.setReconnectionDate(LocalDate.now().minusDays(7));
            connection.setNotes("Water supply restored and pressure tested");
            connection.setAuthorisedBy("Facilities Manager");
            connection.setAuthorisationProof("/seed/docs/property/reconnection-approval.pdf");
            connection.setEnteredBy("ops.manager@edupack.local");
            connectionRepository.save(connection);
        }
    }

    private void seedHostel() {
        List<HostelDetail> hostels = hostelDetailRepository.findAll();
        List<AdmissionStudent> students = studentRepository.findAll();
        if (amenityRepository.count() == 0) {
            String[][] amenities = {
                    {"Wi-Fi Internet", "High speed campus Wi-Fi", "AVAILABLE", "0", "Quiet hours after 22:00"},
                    {"Laundry Room", "Coin-operated washing machines", "AVAILABLE", "2.00", "Booking required"},
                    {"Study Lounge", "24-hour quiet study room", "AVAILABLE", "0", "No food allowed"},
                    {"Gym", "Basic fitness equipment", "LIMITED", "5.00", "Induction required"}
            };
            for (String[] a : amenities) {
                HostelAmenity amenity = new HostelAmenity();
                amenity.setName(a[0]);
                amenity.setDescription(a[1]);
                amenity.setAvailability(a[2]);
                amenity.setCost(Double.parseDouble(a[3]));
                amenity.setRulesAndRegulations(a[4]);
                amenity.setAccessibility(true);
                amenity.setAdditionalServices("Available to registered residents");
                amenityRepository.save(amenity);
            }
        }
        if (!hostels.isEmpty() && commentRepository.count() == 0 && !students.isEmpty()) {
            int i = 0;
            for (HostelDetail hostel : hostels) {
                HostelComment comment = new HostelComment();
                comment.setHostel(hostel);
                comment.setStudent(students.get(i % students.size()));
                comment.setMessage("Hostel facilities are clean and warden support is responsive.");
                commentRepository.save(comment);
                i++;
            }
        }
        if (!hostels.isEmpty() && maintenanceRepository.count() == 0) {
            int i = 0;
            for (HostelDetail hostel : hostels) {
                HostelMaintenance maintenance = new HostelMaintenance();
                maintenance.setHostel(hostel);
                maintenance.setDescription(i == 0 ? "Replace faulty geyser in Block A" : "Repair corridor lighting on first floor");
                maintenance.setStatus(i == 0 ? "IN_PROGRESS" : "PENDING");
                maintenance.setAssignedTo(i == 0 ? "Facilities Technician" : "Electrician");
                maintenanceRepository.save(maintenance);
                i++;
            }
        }
    }

    private void seedLibraryReviews() {
        if (bookReviewRepository.count() > 0) {
            return;
        }
        List<LibraryBook> books = bookRepository.findAll();
        List<User> users = userRepository.findAll();
        if (books.isEmpty() || users.isEmpty()) {
            return;
        }
        String[] comments = {
                "Very useful reference for my coursework.",
                "Clear explanations and good examples.",
                "Recommended for first-year students.",
                "Excellent coverage of the topic.",
                "Practical and easy to follow."
        };
        for (int i = 0; i < Math.min(5, books.size()) && i < users.size(); i++) {
            LibraryBookReview review = new LibraryBookReview();
            review.setUser(users.get(i));
            review.setBook(books.get(i));
            review.setRating(3 + (i % 3));
            review.setComment(comments[i % comments.length]);
            review.setReviewDate(LocalDateTime.now().minusDays(i + 1));
            bookReviewRepository.save(review);
        }
    }

    private void seedHrExtras() {
        List<HumanResourceEmployee> employees = employeeRepository.findAll();
        if (employees.isEmpty()) {
            return;
        }
        if (dependantRepository.count() == 0) {
            int i = 0;
            for (HumanResourceEmployee employee : employees) {
                HumanResourceEmployeeDependant dependant = new HumanResourceEmployeeDependant();
                dependant.setEmployee(employee);
                dependant.setFullname((i % 2 == 0 ? "Spouse of " : "Child of ") + employee.getFirstname() + " " + employee.getLastname());
                dependant.setGender(i % 2 == 0 ? Gender.FEMALE : Gender.MALE);
                dependant.setNationalId("63-" + String.format("%06d", 400000 + i) + "-D-01");
                dependant.setRelationship(i % 2 == 0 ? "Spouse" : "Child");
                dependantRepository.save(dependant);
                i++;
            }
        }
        if (employeeDocumentRepository.count() == 0) {
            String[][] docs = {
                    {"National ID Copy", "/seed/docs/hr/national-id.pdf"},
                    {"Employment Contract", "/seed/docs/hr/employment-contract.pdf"},
                    {"Academic Certificates", "/seed/docs/hr/academic-certificates.pdf"}
            };
            int i = 0;
            for (HumanResourceEmployee employee : employees) {
                String[] d = docs[i % docs.length];
                HumanResourceEmployeeDocument doc = new HumanResourceEmployeeDocument();
                doc.setEmployee(employee);
                doc.setName(d[0]);
                doc.setFile(d[1]);
                doc.setDescription(d[0] + " for " + employee.getFirstname() + " " + employee.getLastname());
                employeeDocumentRepository.save(doc);
                i++;
            }
        }
        if (leaveTypeRepository.count() == 0) {
            String[][] types = {
                    {"Annual Leave", "Paid annual vacation leave", "Permanent employees", "30", "true", "2.5", "60", "true"},
                    {"Sick Leave", "Paid sick leave with medical certificate", "All employees", "14", "true", "1.0", "14", "false"},
                    {"Maternity Leave", "Paid maternity leave", "Female employees", "90", "true", "0", "0", "false"},
                    {"Study Leave", "Paid study leave for approved programmes", "Confirmed employees", "10", "true", "0.5", "10", "false"},
                    {"Unpaid Leave", "Leave without pay by approval", "All employees", "30", "false", "0", "0", "false"}
            };
            for (String[] t : types) {
                HumanResourceLeaveType type = new HumanResourceLeaveType();
                type.setName(t[0]);
                type.setDescription(t[1]);
                type.setEligibilityCriteria(t[2]);
                type.setDuration(Integer.parseInt(t[3]));
                type.setIsPaid(Boolean.parseBoolean(t[4]));
                type.setAccrualRate(Double.parseDouble(t[5]));
                type.setMaximumAccumulation(Integer.parseInt(t[6]));
                type.setCarryoverAllowed(Boolean.parseBoolean(t[7]));
                type.setUsageRestrictions("Approval by supervisor and HR");
                type.setIsRecurring(true);
                leaveTypeRepository.save(type);
            }
        }
        List<HumanResourceLeaveType> leaveTypes = leaveTypeRepository.findAll();
        if (!leaveTypes.isEmpty() && leaveBalanceRepository.count() == 0) {
            for (int i = 0; i < employees.size(); i++) {
                HumanResourceLeaveBalance balance = new HumanResourceLeaveBalance();
                balance.setEmployee(employees.get(i));
                balance.setLeaveType(leaveTypes.get(i % leaveTypes.size()));
                balance.setBalance(7 + (i % 15));
                leaveBalanceRepository.save(balance);
            }
        }
        if (!leaveTypes.isEmpty() && leaveApplicationRepository.count() == 0) {
            LeaveStatus[] statuses = {LeaveStatus.APPROVED, LeaveStatus.PENDING, LeaveStatus.REJECTED};
            for (int i = 0; i < Math.min(6, employees.size()); i++) {
                HumanResourceLeaveApplication application = new HumanResourceLeaveApplication();
                application.setEmployee(employees.get(i));
                application.setLeaveType(leaveTypes.get(i % Math.min(2, leaveTypes.size())));
                application.setStartDate(LocalDate.now().plusDays(5 + i * 3L));
                application.setEndDate(LocalDate.now().plusDays(8 + i * 3L));
                application.setReason(i % 3 == 0 ? "Family matters" : (i % 3 == 1 ? "Medical appointment" : "Personal study break"));
                application.setStatus(statuses[i % statuses.length]);
                leaveApplicationRepository.save(application);
            }
        }
    }
}
