package com.gradlemedium200.core.aop;

import com.gradlemedium200.core.annotation.Secured;
import com.gradlemedium200.core.exception.AuthorizationException;
import com.gradlemedium200.core.security.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Aspect that enforces security constraints based on the @Secured annotation.
 * It intercepts method calls and checks if the current user has the required permissions.
 */
@Aspect
@Component
@Order(1) // High priority to ensure security checks happen before other aspects
public class SecurityAspect {

    private static final Logger logger = LoggerFactory.getLogger(SecurityAspect.class);
    
    private final SecurityContext securityContext;

    /**
     * Constructor for SecurityAspect.
     * 
     * @param securityContext the security context for security checks
     */
    @Autowired
    public SecurityAspect(SecurityContext securityContext) {
        this.securityContext = securityContext;
    }

    /**
     * Intercepts methods annotated with @Secured and checks security constraints
     * before allowing method execution.
     *
     * @param proceedingJoinPoint the join point representing the intercepted method
     * @param secured the Secured annotation with security constraints
     * @return the result of the method execution if security checks pass
     * @throws Throwable if an error occurs during method execution or security checks fail
     */
    @Around("@annotation(secured)")
    public Object checkSecured(ProceedingJoinPoint proceedingJoinPoint, Secured secured) throws Throwable {
        logger.debug("Checking security constraints for method: {}", proceedingJoinPoint.getSignature().getName());
        
        // Check authentication if required
        if (secured.requireAuthentication()) {
            checkAuthenticated();
        }
        
        // Check roles if specified
        String[] roles = secured.value();
        if (roles.length > 0) {
            boolean hasRole = false;
            for (String role : roles) {
                try {
                    checkRole(role);
                    hasRole = true;
                    break; // User has at least one required role
                } catch (AuthorizationException e) {
                    // Continue checking other roles
                }
            }
            
            if (!hasRole) {
                // If we get here, the user doesn't have any of the required roles
                String methodName = proceedingJoinPoint.getSignature().getName();
                String requiredRoles = Arrays.toString(roles);
                String username = securityContext.getCurrentUsername();
                
                throw new AuthorizationException(
                    "User does not have required roles to access this resource",
                    requiredRoles,
                    username
                );
            }
        }
        
        // All security checks passed, proceed with method execution
        return proceedingJoinPoint.proceed();
    }

    /**
     * Checks if the current user has the specified role.
     * Throws AuthorizationException if the user doesn't have the role.
     *
     * @param role the role to check
     * @throws AuthorizationException if the user doesn't have the specified role
     */
    public void checkRole(String role) {
        logger.debug("Checking if user has role: {}", role);
        
        if (!securityContext.hasRole(role)) {
            String username = securityContext.getCurrentUsername();
            
            // FIXME: Consider using a more specific exception type or adding more context
            throw new AuthorizationException(
                "User does not have required role to access this resource",
                role,
                username
            );
        }
    }

    /**
     * Checks if the current user is authenticated.
     * Throws AuthorizationException if the user is not authenticated.
     *
     * @throws AuthorizationException if the user is not authenticated
     */
    public void checkAuthenticated() {
        logger.debug("Checking if user is authenticated");
        
        if (!securityContext.isAuthenticated()) {
            // TODO: Consider redirecting to login page instead of throwing exception in web applications
            throw new AuthorizationException("User is not authenticated");
        }
    }
    
    /**
     * Additional pointcut that checks for @Secured annotations at the class level.
     * This allows securing all methods in a class with a single annotation.
     */
    @Around("execution(* (@com.gradlemedium200.core.annotation.Secured *).*(..)) && !@annotation(com.gradlemedium200.core.annotation.Secured)")
    public Object checkSecuredClass(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        Class<?> targetClass = proceedingJoinPoint.getTarget().getClass();
        Secured secured = targetClass.getAnnotation(Secured.class);
        
        if (secured != null) {
            return checkSecured(proceedingJoinPoint, secured);
        }
        
        // This should never happen given the pointcut expression
        return proceedingJoinPoint.proceed();
    }
}