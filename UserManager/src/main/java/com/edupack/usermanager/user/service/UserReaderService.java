package com.edupack.usermanager.user.service;

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.AbstractReaderService;
import com.edupack.usermanager.user.repository.UserRepository;
import com.edupack.usermanager.user.model.User;
import org.springframework.stereotype.Service;

import static java.util.Objects.nonNull;

@Service
public class UserReaderService extends AbstractReaderService<User> {

    private final UserRepository userRepository;

    public UserReaderService(UserRepository userRepository) {
        super(userRepository);
        this.userRepository = userRepository;
    }

    public User findUser(long userId, String username, String email) {

        if (nonNull(username)) {
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RecordNotFoundException("User record was not found"));
        }

        if (nonNull(email)) {
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new RecordNotFoundException("User record was not found"));
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundException("User record was not found"));

    }

}
