package com.edupack.encryption;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
@Import(EncdecConfiguration.class)
public @interface EnableEncryption {
}
