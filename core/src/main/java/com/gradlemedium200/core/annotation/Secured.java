package com.gradlemedium200.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation that specifies security constraints for methods.
 * Methods annotated with @Secured will be intercepted by the SecurityAspect
 * to verify that the current user has appropriate permissions.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Secured {
    
    /**
     * The roles that are allowed to access the annotated method.
     * If the array is empty, the method requires authentication but no specific role.
     * 
     * @return the roles allowed to access the method
     */
    String[] value() default {};
    
    /**
     * Whether the annotated method requires authentication.
     * Default is true.
     * 
     * @return true if authentication is required, false otherwise
     */
    boolean requireAuthentication() default true;
}