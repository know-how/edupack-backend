package com.edupack.security.jwt;

import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import com.edupack.usermanager.user.repository.UserRepository;
import lombok.val;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("jwtUserDetailsService")
public class JwtUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public JwtUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        val user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User record not found"));

        user.getUserGroups().stream()
                .flatMap(group -> group.getRoute().stream())
                .map(ModulePermissionSyncService::authorityName)
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .forEach(user::addAuthority);

        boolean admin = user.getUserGroups().stream()
                .anyMatch(group -> "ADMIN".equalsIgnoreCase(group.getName()));
        if (admin) {
            user.addAuthority(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        return user;
    }
}
