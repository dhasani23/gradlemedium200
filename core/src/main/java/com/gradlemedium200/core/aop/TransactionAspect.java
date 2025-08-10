package com.gradlemedium200.core.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * Aspect for transaction management.
 * 
 * This aspect provides programmatic transaction management around methods
 * annotated with @Transactional or in service layer packages. It ensures
 * proper transaction boundaries and handles rollbacks on exceptions.
 */
@Aspect
@Component
public class TransactionAspect {

    private static final Logger logger = LoggerFactory.getLogger(TransactionAspect.class);
    
    private final PlatformTransactionManager transactionManager;
    
    /**
     * Constructor with required transaction manager dependency.
     * 
     * @param transactionManager The transaction manager to be used for transaction control
     */
    @Autowired
    public TransactionAspect(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }
    
    /**
     * Around advice that manages transactions for method executions.
     * This applies to methods annotated with @Transactional or methods in service classes.
     * 
     * @param proceedingJoinPoint The join point for the intercepted method
     * @return The result of the method execution
     * @throws Throwable if an error occurs during method execution
     */
    @Around("@annotation(org.springframework.transaction.annotation.Transactional) || " +
            "within(com.gradlemedium200.*.service.*)")
    public Object manageTransaction(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        String methodName = proceedingJoinPoint.getSignature().getName();
        MethodSignature signature = (MethodSignature) proceedingJoinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        
        logger.debug("Beginning transaction for {}.{}", className, methodName);
        
        // Define transaction attributes
        DefaultTransactionDefinition definition = new DefaultTransactionDefinition();
        definition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        definition.setIsolationLevel(TransactionDefinition.ISOLATION_DEFAULT);
        
        // Check if method is read-only
        if (isReadOnlyOperation(methodName)) {
            definition.setReadOnly(true);
            logger.trace("Setting transaction as read-only for {}", methodName);
        }
        
        // Start transaction
        TransactionStatus status = transactionManager.getTransaction(definition);
        Object result;
        
        try {
            // Execute the actual method
            result = proceedingJoinPoint.proceed();
            
            // Commit transaction if everything went well
            if (!status.isCompleted()) {
                transactionManager.commit(status);
                logger.debug("Committed transaction for {}.{}", className, methodName);
            }
        } catch (Throwable throwable) {
            // Roll back transaction on exception
            if (!status.isCompleted()) {
                logger.warn("Rolling back transaction for {}.{} due to exception: {}", 
                         className, methodName, throwable.getMessage());
                transactionManager.rollback(status);
            }
            
            // Re-throw the exception
            throw throwable;
        }
        
        return result;
    }
    
    /**
     * Helper method to determine if a method should be treated as read-only.
     * This is based on method name conventions.
     * 
     * @param methodName The name of the method
     * @return true if the method should be treated as read-only, false otherwise
     */
    private boolean isReadOnlyOperation(String methodName) {
        String name = methodName.toLowerCase();
        
        // FIXME: This is a simple heuristic - consider using annotations instead
        return name.startsWith("get") || name.startsWith("find") || 
               name.startsWith("load") || name.startsWith("read") || 
               name.startsWith("is") || name.startsWith("has") || 
               name.startsWith("exists") || name.startsWith("count");
    }
    
    /**
     * TODO: Add support for configurable transaction timeouts
     * TODO: Implement transaction attribute customization based on annotations
     * TODO: Add monitoring and metrics for transaction durations
     */
}