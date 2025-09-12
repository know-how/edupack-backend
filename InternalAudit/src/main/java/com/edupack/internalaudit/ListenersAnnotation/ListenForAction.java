package com.edupack.internalaudit.ListenersAnnotation;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.internalaudit.AOP
 * @DATE : 08/30/2025-23:35
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to trigger audit logging for a method.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ListenForAction {
    /**
     * The name of the module where the action is performed.
     */
    String module() default "";

    /**
     * The description of the action being performed.
     */
    String action() default "";
}

