package com.edupack.seed;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.Repositories.HumanResourceDepartmentRepository;
import com.edupack.Hr.context.Repositories.HumanResourceSectionRepository;
import com.edupack.Hr.context.Repositories.HumanResourceSubDepartmentRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.usermanager.group.Models.UserGroup;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeedHelpers {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final HumanResourceDepartmentRepository departmentRepository;
    private final HumanResourceSubDepartmentRepository subDepartmentRepository;
    private final HumanResourceSectionRepository sectionRepository;

    public User ensureUser(String username, String email, UserGroup group, UserSourceType sourceType,
                           Long sourceId, Campus campus) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(SeedContext.PASSWORD));
            user.setEnabled(true);
            user.setSourceType(sourceType);
            user.setSourceId(sourceId);
            user.setCampus(campus);
            if (group != null) {
                user.addGroup(group);
            }
            return userRepository.save(user);
        });
    }

    public HumanResourceDepartment findDepartment(String code) {
        return departmentRepository.findAll().stream()
                .filter(d -> !d.isDeleted() && code.equalsIgnoreCase(d.getCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Department not found: " + code));
    }

    public HumanResourceSubDepartment findSubDepartment(String code) {
        return subDepartmentRepository.findAll().stream()
                .filter(d -> !d.isDeleted() && code.equalsIgnoreCase(d.getCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Sub-department not found: " + code));
    }

    public HumanResourceSection findSection(String code) {
        return sectionRepository.findAll().stream()
                .filter(d -> !d.isDeleted() && code.equalsIgnoreCase(d.getCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Section not found: " + code));
    }
}
