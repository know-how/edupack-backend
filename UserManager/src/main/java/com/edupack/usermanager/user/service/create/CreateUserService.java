package com.edupack.usermanager.user.service.create;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.SingleResponsibilityActioningService;
import com.edupack.commons.service.UserSource;
import com.edupack.supplier.Repositories.SupplierRepository;
import com.edupack.usermanager.group.Repositories.GroupRepository;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.service.commands.CreateUserCommand;
import com.edupack.usermanager.user.service.password.PasswordGenerator;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.edupack.commons.validations.Validations.validate;

@Service
@Transactional
public class CreateUserService implements SingleResponsibilityActioningService<User, CreateUserCommand> {

    private final PasswordEncoder passwordEncoder;

    private final PasswordGenerator passwordGenerator;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    private final AdmissionStudentRepository studentRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final SupplierRepository supplierRepository;
    private final GroupRepository groupRepository;

    public CreateUserService(PasswordEncoder passwordEncoder,
            PasswordGenerator passwordGenerator,
            UserRepository userRepository, ApplicationEventPublisher applicationEventPublisher,
            AdmissionStudentRepository studentRepository, HumanResourceEmployeeRepository employeeRepository,
            SupplierRepository supplierRepository, GroupRepository groupRepository) {
        this.passwordEncoder = passwordEncoder;
        this.passwordGenerator = passwordGenerator;
        this.userRepository = userRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.studentRepository = studentRepository;
        this.employeeRepository = employeeRepository;
        this.supplierRepository = supplierRepository;
        this.groupRepository = groupRepository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyAuthority('USERMANAGER:POST:/v1/user/create-user') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User execute(CreateUserCommand createUserCommand) {

        // 1. Fetch the source entity based on type and ID
        UserSource source = findUserSource(createUserCommand.getSourceId(), createUserCommand.getSourceType());

        validate(createUserCommand);

        // 2. Check if a user for this source already exists
        if (userRepository.existsBySourceIdAndSourceType(createUserCommand.getSourceId(),
                UserSourceType.valueOf(createUserCommand.getSourceType()))) {
            throw new IllegalStateException("A user account already exists for this person.");
        }

        if (userRepository.existsByUsername(createUserCommand.getUsername())) {
            throw new InvalidRequestException("User with the same username [" + createUserCommand.getUsername() + "] " +
                    "already exist");
        }

        if (userRepository.existsByEmail(createUserCommand.getEmail())) {
            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
                    "already exist");
        }

        val groupIds = createUserCommand.getGroupIds() == null
                ? new java.util.HashSet<Long>()
                : new java.util.HashSet<>(createUserCommand.getGroupIds());
        if (groupIds.isEmpty()) {
            throw new InvalidRequestException("At least one group should be provided");
        }
        val groups = groupRepository.findAllById(groupIds);
        if (groups.size() != groupIds.size()) {
            throw new RecordNotFoundException("One or more groups were not found");
        }

        val user = User.fromCommand(createUserCommand);
        groups.forEach(user::addGroup);

        val password = passwordGenerator.generate();

        user.setPassword(passwordEncoder.encode(password));

        val persistedUser = userRepository.save(user);

        val newUserEvent = new NewUserEvent(persistedUser, password);

        applicationEventPublisher.publishEvent(newUserEvent);

        return (User) persistedUser;
    }

    private UserSource findUserSource(Long id, String type) {
        switch (type.toUpperCase()) {
            case "STUDENT":
                return studentRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));
            case "EMPLOYEE":
                return employeeRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + id));
            case "SUPPLIER":
                return supplierRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Supplier not found with ID: " + id));
            default:
                throw new IllegalArgumentException("Unknown user source type: " + type);
        }
    }
}
