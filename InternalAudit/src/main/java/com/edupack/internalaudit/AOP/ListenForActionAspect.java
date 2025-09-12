package com.edupack.internalaudit.AOP;

import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import com.edupack.internalaudit.services.InternalAuditService;
import com.edupack.internalaudit.services.commands.CreateInternalAudit;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.AOP
 * @Date 28/09/2023
 */
// Aspect-Oriented Programming
@Aspect
@Component
@Slf4j
public class ListenForActionAspect {

    private final InternalAuditService internalAuditService;

    public ListenForActionAspect(InternalAuditService internalAuditService) {
        this.internalAuditService = internalAuditService;
    }

    @Pointcut("@annotation(listenForAction)")
    public void listenForActionPointcut(ListenForAction listenForAction) {
    }

    @AfterReturning(pointcut = "listenForActionPointcut(listenForAction)")
    public void afterListenForAction(JoinPoint joinPoint, ListenForAction listenForAction) {
        try {
            // Get the user's name from the security context
            val authentication = SecurityContextHolder.getContext().getAuthentication();
            String employeeName = "System"; // Default to a system user

            if (authentication != null && authentication.isAuthenticated()) {
                val principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    employeeName = ((UserDetails) principal).getUsername();
                } else if (principal instanceof String) {
                    employeeName = (String) principal;
                }
            }

            // Build the audit log command
            val auditCommand = new CreateInternalAudit();
            auditCommand.setModule(listenForAction.module());
            auditCommand.setAction(listenForAction.action());

            // Get the URL from the JoinPoint (aspects can be more flexible)
            auditCommand.setUrl(joinPoint.getSignature().toShortString());

            auditCommand.setEmployeeName(employeeName);

            // Persist the audit log
            internalAuditService.create(auditCommand);
        } catch (Exception e) {
            log.error("Failed to create audit log for action: {}", listenForAction.action(), e);
        }
    }
}