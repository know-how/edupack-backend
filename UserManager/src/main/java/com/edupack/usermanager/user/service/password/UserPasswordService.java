package com.edupack.usermanager.user.service.password;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.usermanager.user.repository.TokenRepository;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.Token;
import com.edupack.usermanager.user.service.UserReaderService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.Date;
import java.time.LocalDateTime;
import java.util.Date;

import static com.edupack.commons.validations.Validations.validate;

@Service
@Transactional
@Slf4j
public class UserPasswordService {

    private final UserReaderService userReaderService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final TokenRepository tokenRepository;

    private final PasswordGenerator passwordGenerator;

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    public UserPasswordService(UserReaderService userReaderService,
                               ApplicationEventPublisher applicationEventPublisher,
                               TokenRepository tokenRepository,
                               PasswordGenerator passwordGenerator,
                               PasswordEncoder passwordEncoder,
                               UserRepository userRepository) {
        this.userReaderService = userReaderService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.tokenRepository = tokenRepository;
        this.passwordGenerator = passwordGenerator;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void forgotPassword(ForgotPasswordContext forgotPasswordContext) {

        val user = userReaderService.findUser(0, forgotPasswordContext.getUsername(),
                forgotPasswordContext.getEmail());

        val token = tokenRepository.findByUser_Id(user.getId())
                .orElse(new Token());

        token.setExpiryDate(Timestamp.valueOf(LocalDateTime.now().plusHours(6)));
        token.setUser(user);

        String tokenValue = passwordGenerator.generate();

        while (tokenRepository.existsByValue(tokenValue)) {

            tokenValue = passwordGenerator.generate();

        }

        token.setValue(tokenValue);

        val persistedToken = tokenRepository.save(token);

        val forgotPasswordEvent = new ForgotPasswordEvent(persistedToken);

        applicationEventPublisher.publishEvent(forgotPasswordEvent);

    }

    public void resetPassword(ResetPasswordContext resetPasswordContext) {

        validate(resetPasswordContext);

        if (!resetPasswordContext.getPassword().equals(resetPasswordContext.getConfirmPassword())) {
            throw new InvalidRequestException("Password and confirm password do not match");
        }

        val tokenValue = resetPasswordContext.getToken();

        val token = tokenRepository.findByValue(tokenValue)
                .orElseThrow(() -> new RecordNotFoundException("Token record was not found"));

        val user = token.getUser();

        user.setPassword(passwordEncoder.encode(resetPasswordContext.getPassword()));

        userRepository.save(user);

        token.setExpiryDate(new Date());

        token.setExpired(true);

        tokenRepository.save(token);

    }

    public void changePassword(UpdatePasswordContext updatePasswordContext) {

        validate(updatePasswordContext);

        if (!updatePasswordContext.getPassword().equals(updatePasswordContext.getConfirmPassword())) {
            throw new InvalidRequestException("Password and confirm password do not match");
        }

        val oldPassword = updatePasswordContext.getOldPassword();

        val user = userReaderService.findUser(0, updatePasswordContext.getUsername(), null);

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidRequestException("Invalid old password");
        }

        user.setPassword(passwordEncoder.encode(updatePasswordContext.getPassword()));

        userRepository.save(user);

    }

}
