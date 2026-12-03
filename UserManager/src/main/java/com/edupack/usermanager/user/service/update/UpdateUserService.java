package com.edupack.usermanager.user.service.update;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.service.UserReaderService;
import com.edupack.usermanager.user.service.commands.UpdateUserCommand;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.edupack.commons.validations.Validations.validate;

@Service
@Slf4j
@Transactional
public class UpdateUserService {

    private final UserRepository userRepository;

    private final UserReaderService userReaderService;

    private final ApplicationEventPublisher applicationEventPublisher;

    public UpdateUserService(UserRepository userRepository, UserReaderService userReaderService,
                             ApplicationEventPublisher applicationEventPublisher) {
        this.userRepository = userRepository;
        this.userReaderService = userReaderService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @PreAuthorize("hasAnyAuthority('USERMANAGER:PUT:/v1/user/update-user/{userId}') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User update(UpdateUserCommand updateUserCommand) {

        return updateUser(updateUserCommand);

    }

    @PreAuthorize("hasAnyAuthority('USERMANAGER:PATCH:/v1/user/activate-user/{userId}') or hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public User changeUserStatus(long userId, boolean status) {

        val user = userReaderService.findUser(userId, null, null);

        user.setEnabled(status);

        val updatedUser = userRepository.save(user);

        val userAccountStatusChangeEvent = new UserAccountStatusChangeEvent(updatedUser);

        applicationEventPublisher.publishEvent(userAccountStatusChangeEvent);

        return updatedUser;

    }

    @PreAuthorize("#updateUserCommand.username == authentication.principal.username")
    public User updateMyAccount(UpdateUserCommand updateUserCommand) {
        return updateUser(updateUserCommand);
    }

    public User updateUser(UpdateUserCommand updateUserCommand) {

        validate(updateUserCommand);

        userRepository.findByEmail(updateUserCommand.getEmail())
                .filter(user ->
                        !user.getUsername().equals(updateUserCommand.getUsername()) || (user.getId() != updateUserCommand.getId()))
                .ifPresent(user -> {
                    throw new InvalidRequestException("Email is already being used by another account");
                });

        val user = userReaderService.findUser(updateUserCommand.getId(), updateUserCommand.getUsername(), null);

        user.setEmail(updateUserCommand.getEmail());

        return userRepository.save(user);
    }
}
