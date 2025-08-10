package com.gradlemedium200.core.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

/**
 * Aspect for logging method calls and exceptions.
 * This aspect provides comprehensive logging capabilities for the application:
 * - Logging before method execution
 * - Logging after method execution
 * - Logging after successful method execution with return value
 * - Logging after method throws an exception
 * - Logging around method execution with timing information
 */
@Aspect
@Component
public class LoggingAspect {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * Log before method execution.
     * This advice logs method entry with parameters.
     * 
     * @param joinPoint the join point representing the method execution
     */
    @Before("execution(* com.gradlemedium200..*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        logger.debug("Entering: {}.{}() with arguments: {}", 
                className, 
                methodName, 
                Arrays.toString(args));
        
        // For sensitive data, we might want to mask certain parameters
        // TODO: Implement parameter masking for sensitive data (passwords, etc.)
    }

    /**
     * Log after method execution.
     * This advice logs after method completion regardless of outcome.
     * 
     * @param joinPoint the join point representing the method execution
     */
    @After("execution(* com.gradlemedium200..*.*(..))")
    public void logAfter(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        logger.debug("Exited: {}.{}()", className, methodName);
    }

    /**
     * Log after method returns successfully.
     * This advice logs the method's return value.
     * 
     * @param joinPoint the join point representing the method execution
     * @param result the value returned by the method
     */
    @AfterReturning(
        pointcut = "execution(* com.gradlemedium200..*.*(..))",
        returning = "result"
    )
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        // For large result objects, consider limiting the logging
        String resultString = (result != null) ? result.toString() : "null";
        if (resultString.length() > 100) {
            // FIXME: This simple truncation might break JSON or other formats
            resultString = resultString.substring(0, 97) + "...";
        }
        
        logger.debug("{}.{}() returned: {}", 
                className, 
                methodName, 
                resultString);
    }

    /**
     * Log after method throws an exception.
     * This advice logs the exception details when a method fails.
     * 
     * @param joinPoint the join point representing the method execution
     * @param error the exception thrown by the method
     */
    @AfterThrowing(
        pointcut = "execution(* com.gradlemedium200..*.*(..))",
        throwing = "error"
    )
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        logger.error("Exception in {}.{}() with cause = '{}'", 
                className, 
                methodName, 
                error.getCause() != null ? error.getCause() : "NULL");
                
        logger.error("Exception details: ", error);
    }

    /**
     * Log around method execution with timing.
     * This advice measures and logs method execution time.
     * 
     * @param proceedingJoinPoint the proceeding join point representing the method execution
     * @return the result of the method execution
     * @throws Throwable if the method execution throws an exception
     */
    @Around("execution(* com.gradlemedium200..*.*(..))")
    public Object logAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        String className = proceedingJoinPoint.getTarget().getClass().getSimpleName();
        String methodName = proceedingJoinPoint.getSignature().getName();
        MethodSignature signature = (MethodSignature) proceedingJoinPoint.getSignature();
        
        // Get full method signature for better identification
        String fullMethodSignature = signature.getDeclaringTypeName() + "." + signature.getName();

        // Log method start with parameters
        logger.debug("Executing: {} with arguments: {}", 
                fullMethodSignature,
                Arrays.toString(proceedingJoinPoint.getArgs()));
        
        // Measure execution time
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        Object result = null;
        try {
            // Execute the actual method
            result = proceedingJoinPoint.proceed();
            return result;
        } catch (Throwable throwable) {
            // Log the exception but don't handle it - let it propagate
            logger.error("Exception during execution of {}: {}", 
                    fullMethodSignature, 
                    throwable.getMessage());
            throw throwable;
        } finally {
            // Stop the timer and log execution time
            stopWatch.stop();
            
            // Log execution time if it's longer than a threshold
            long executionTimeMillis = stopWatch.getTotalTimeMillis();
            if (executionTimeMillis > 500) {
                // FIXME: This threshold should be configurable
                logger.warn("{}.{}() execution time: {} ms (slow execution)", 
                        className, 
                        methodName, 
                        executionTimeMillis);
            } else {
                logger.debug("{}.{}() execution time: {} ms", 
                        className, 
                        methodName, 
                        executionTimeMillis);
            }
        }
    }
}