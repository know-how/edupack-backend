package com.edupack.internalaudit.AOP;

import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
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
public class ListenForActionAspect {
    @Pointcut("@annotation(listenForAction)")
    public void listenForActionPointcut(ListenForAction listenForAction) {
    }

    @AfterReturning(pointcut = "listenForActionPointcut(listenForAction)", returning = "result")
    public void afterListenForAction(JoinPoint joinPoint, ListenForAction listenForAction, Object result) {
        String module = listenForAction.module();
        String action = listenForAction.action();
        // Use the module name and the result as needed
        // You can perform any necessary operations or store the data in a centralized location
    }
}
