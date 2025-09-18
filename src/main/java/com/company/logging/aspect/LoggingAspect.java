package com.company.logging.aspect;

import com.company.logging.annotation.Loggable;
import com.company.logging.util.LoggingUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * Aspect for handling @Loggable annotation-driven logging.
 * This aspect intercepts methods or classes annotated with @Loggable
 * and provides standardized logging output.
 */
@Aspect
@Component
@Order(1) // Ensure this runs before other aspects
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Around advice for methods annotated with @Loggable or methods in classes annotated with @Loggable
     */
    @Around("@within(com.company.logging.annotation.Loggable) || @annotation(com.company.logging.annotation.Loggable)")
    public Object logMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // Get the @Loggable annotation (either from method or class level)
        Loggable loggable = getLoggableAnnotation(method);
        
        if (loggable == null) {
            // This shouldn't happen due to pointcut, but safety check
            return joinPoint.proceed();
        }

        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        String prefix = loggable.prefix().isEmpty() ? className : loggable.prefix();
        
        Logger methodLogger = LoggerFactory.getLogger(className);
        
        long startTime = System.currentTimeMillis();
        String correlationId = LoggingUtil.getOrGenerateCorrelationId();
        
        try {
            // Log method entry
            if (loggable.logArgs()) {
                String args = LoggingUtil.formatArguments(joinPoint.getArgs(), loggable.maxLogLength());
                logAtLevel(methodLogger, loggable.level(), 
                    "ENTRY [{}] {}.{}() with arguments: {}", 
                    correlationId, prefix, methodName, args);
            } else {
                logAtLevel(methodLogger, loggable.level(), 
                    "ENTRY [{}] {}.{}()", 
                    correlationId, prefix, methodName);
            }

            // Execute the method
            Object result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;

            // Log method exit
            StringBuilder exitMessage = new StringBuilder();
            exitMessage.append("EXIT [").append(correlationId)
                      .append("] ").append(prefix).append(".").append(methodName).append("()");
            
            if (loggable.logResult()) {
                String resultStr = LoggingUtil.formatResult(result, loggable.maxLogLength());
                exitMessage.append(" with result: ").append(resultStr);
            }
            
            if (loggable.logExecutionTime()) {
                exitMessage.append(" [Execution time: ").append(executionTime).append("ms]");
            }

            logAtLevel(methodLogger, loggable.level(), exitMessage.toString());
            
            return result;
            
        } catch (Exception ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log method exception
            logAtLevel(methodLogger, Loggable.LogLevel.ERROR, 
                "EXCEPTION [{}] {}.{}() threw exception: {} [Execution time: {}ms]", 
                correlationId, prefix, methodName, ex.getMessage(), executionTime);
            
            throw ex;
        }
    }

    /**
     * Get the @Loggable annotation from method or class level
     */
    private Loggable getLoggableAnnotation(Method method) {
        // Check method level first
        Loggable methodLevel = method.getAnnotation(Loggable.class);
        if (methodLevel != null) {
            return methodLevel;
        }
        
        // Check class level
        return method.getDeclaringClass().getAnnotation(Loggable.class);
    }

    /**
     * Log at the specified level
     */
    private void logAtLevel(Logger logger, Loggable.LogLevel level, String message, Object... args) {
        switch (level) {
            case TRACE:
                logger.trace(message, args);
                break;
            case DEBUG:
                logger.debug(message, args);
                break;
            case INFO:
                logger.info(message, args);
                break;
            case WARN:
                logger.warn(message, args);
                break;
            case ERROR:
                logger.error(message, args);
                break;
            default:
                logger.info(message, args);
        }
    }
}