package com.edupack.commons.audit;

import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static java.util.Objects.isNull;

@Slf4j
@Component("utilitiesSystemLoggedInUserAuditorAware")
public class SystemLoggedInUserAuditorAware implements AuditorAware<String> {

    private static final Long DEFAULT_SYSTEM_AUDITOR_ID = 0L;


    @Override
    public Optional<String> getCurrentAuditor() {

        val authentication = SecurityContextHolder.getContext().getAuthentication();

        if (isNull(authentication)) {
            return Optional.empty();
        }

        val principal = authentication.getPrincipal();

        if (principal instanceof String) {
            return Optional.of((String) principal);
        }

        return Optional.of(((UserDetails) authentication.getPrincipal()).getUsername());
    }
}
