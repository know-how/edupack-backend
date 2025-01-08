package com.edupack.usermanager.user.service.create;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.SingleResponsibilityActioningService;
import com.edupack.usermanager.group.service.GroupService;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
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

    private final GroupService groupService;

    public CreateUserService(PasswordEncoder passwordEncoder,
                             PasswordGenerator passwordGenerator,
                             UserRepository userRepository, ApplicationEventPublisher applicationEventPublisher,
                             GroupService groupService) {
        this.passwordEncoder = passwordEncoder;
        this.passwordGenerator = passwordGenerator;
        this.userRepository = userRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.groupService = groupService;
    }

    @Override
    @PreAuthorize("hasAnyAuthority('CREATE_USER') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User execute(CreateUserCommand createUserCommand) {

        validate(createUserCommand);

        if (userRepository.existsByUsername(createUserCommand.getUsername())) {
            throw new InvalidRequestException("User with the same username [" + createUserCommand.getUsername() + "] " +
                    "already exist");
        }

        if (userRepository.existsByEmail(createUserCommand.getEmail())) {
            throw new InvalidRequestException("User with the same email [" + createUserCommand.getEmail() + "] " +
                    "already exist");
        }

        val group = groupService.findById(createUserCommand.getGroupId());

        val user = User.fromCommand(createUserCommand);

        val password = passwordGenerator.generate();

        user.setPassword(passwordEncoder.encode(password));

        user.setUserGroup(group);

        val persistedUser = userRepository.save(user);

        val newUserEvent = new NewUserEvent( persistedUser, password);

        applicationEventPublisher.publishEvent(newUserEvent);

        return (User) persistedUser;
    }
}
