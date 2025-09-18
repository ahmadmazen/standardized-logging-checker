package com.company.logging.aspect;

import com.company.logging.annotation.HasManualLogging;
import com.company.logging.annotation.Loggable;
import com.company.logging.config.LoggingProperties;
import com.company.logging.util.LoggingUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.PatternMatchUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Aspect for automatic logging of Spring components.
 * This aspect automatically logs all public methods in classes annotated with
 * @Component, @Service, @Controller, or @Repository that are not already
 * handled by the @Loggable annotation.
 */
@Aspect
@Component
@Order(2) // Run after LoggingAspect
public class ComponentLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(ComponentLoggingAspect.class);
    
    @Autowired
    private LoggingProperties loggingProperties;
    
    // Methods to exclude from automatic logging
    private static final Set<String> EXCLUDED_METHODS = new HashSet<>(Arrays.asList(
        "toString", "hashCode", "equals", "clone", "finalize",
        "getClass", "notify", "notifyAll", "wait"
    ));

    /**
     * Around advice for Spring component methods that are not already handled by @Loggable
     */
    @Around("(within(@org.springframework.stereotype.Component *) || " +
            "within(@org.springframework.stereotype.Service *) || " +
            "within(@org.springframework.stereotype.Controller *) || " +
            "within(@org.springframework.stereotype.Repository *)) && " +
            "execution(public * *(..)) && " +
            "!@annotation(com.company.logging.annotation.Loggable) && " +
            "!@within(com.company.logging.annotation.Loggable) && " +
            "!@annotation(com.company.logging.annotation.HasManualLogging) && " +
            "!within(com.company.logging..*)")
    public Object logComponentMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        
        // Skip if auto-logging is disabled
        if (!loggingProperties.isAutoLogComponents()) {
            return joinPoint.proceed();
        }
        
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String packageName = method.getDeclaringClass().getPackage().getName();
        
        // === Advanced Filtering Logic ===
        
        // 1. Check package includes/excludes
        if (!isPackageIncluded(packageName)) {
            return joinPoint.proceed();
        }
        
        // 2. Check class name patterns
        if (isClassExcluded(className)) {
            return joinPoint.proceed();
        }
        
        // 3. Check method name patterns
        if (isMethodExcluded(methodName)) {
            return joinPoint.proceed();
        }
        
        // 4. Check for manual logging detection
        if (loggingProperties.isEnableManualLoggingDetection() && hasManualLogging(joinPoint)) {
            logManualLoggingDetected(className, methodName);
            return joinPoint.proceed();
        }
        
        // Skip excluded methods (legacy logic)
        if (EXCLUDED_METHODS.contains(methodName)) {
            return joinPoint.proceed();
        }
        
        // Skip methods that start with "get", "set", "is" if configured to do so
        if (loggingProperties.isSkipGettersSetters() && isGetterSetterMethod(methodName)) {
            return joinPoint.proceed();
        }

        Logger methodLogger = LoggerFactory.getLogger(className);
        
        long startTime = System.currentTimeMillis();
        String correlationId = LoggingUtil.getOrGenerateCorrelationId();
        
        try {
            // Log method entry
            if (loggingProperties.isLogArguments()) {
                String args = LoggingUtil.formatArguments(
                    joinPoint.getArgs(), 
                    loggingProperties.getMaxLogLength()
                );
                methodLogger.info("AUTO-ENTRY [{}] {}.{}() with arguments: {}", 
                    correlationId, className, methodName, args);
            } else {
                methodLogger.info("AUTO-ENTRY [{}] {}.{}()", 
                    correlationId, className, methodName);
            }

            // Execute the method
            Object result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;

            // Log method exit
            if (loggingProperties.isLogResults()) {
                String resultStr = LoggingUtil.formatResult(result, loggingProperties.getMaxLogLength());
                methodLogger.info("AUTO-EXIT [{}] {}.{}() with result: {} [{}ms]", 
                    correlationId, className, methodName, resultStr, executionTime);
            } else {
                methodLogger.info("AUTO-EXIT [{}] {}.{}() [{}ms]", 
                    correlationId, className, methodName, executionTime);
            }
            
            return result;
            
        } catch (Exception ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log method exception
            methodLogger.error("AUTO-EXCEPTION [{}] {}.{}() threw exception: {} [{}ms]", 
                correlationId, className, methodName, ex.getMessage(), executionTime);
            
            throw ex;
        }
    }
    
    /**
     * Check if method is a getter/setter based on naming convention
     */
    private boolean isGetterSetterMethod(String methodName) {
        return (methodName.startsWith("get") && methodName.length() > 3) ||
               (methodName.startsWith("set") && methodName.length() > 3) ||
               (methodName.startsWith("is") && methodName.length() > 2);
    }
    
    // === Advanced Filtering Helper Methods ===
    
    /**
     * Check if the package should be included based on include/exclude patterns
     */
    private boolean isPackageIncluded(String packageName) {
        // If include patterns are specified, check if package matches any of them
        String[] includePatterns = loggingProperties.getIncludePackages();
        if (includePatterns != null && includePatterns.length > 0) {
            boolean matches = Arrays.stream(includePatterns)
                .anyMatch(pattern -> PatternMatchUtils.simpleMatch(pattern, packageName));
            if (!matches) {
                return false;
            }
        }
        
        // Check if package matches any exclude patterns
        String[] excludePatterns = loggingProperties.getExcludePackages();
        if (excludePatterns != null && excludePatterns.length > 0) {
            boolean excluded = Arrays.stream(excludePatterns)
                .anyMatch(pattern -> PatternMatchUtils.simpleMatch(pattern, packageName));
            if (excluded) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Check if the class should be excluded based on class name patterns
     */
    private boolean isClassExcluded(String className) {
        String[] excludePatterns = loggingProperties.getExcludeClassPatterns();
        if (excludePatterns != null && excludePatterns.length > 0) {
            return Arrays.stream(excludePatterns)
                .anyMatch(pattern -> PatternMatchUtils.simpleMatch(pattern, className));
        }
        return false;
    }
    
    /**
     * Check if the method should be excluded based on method name patterns
     */
    private boolean isMethodExcluded(String methodName) {
        String[] excludePatterns = loggingProperties.getExcludeMethodPatterns();
        if (excludePatterns != null && excludePatterns.length > 0) {
            return Arrays.stream(excludePatterns)
                .anyMatch(pattern -> PatternMatchUtils.simpleMatch(pattern, methodName));
        }
        return false;
    }
    
    /**
     * Detect if method or class has manual logging
     * Combines annotation-based detection with logger field detection and @Slf4j detection
     */
    private boolean hasManualLogging(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = joinPoint.getTarget().getClass();
        
        // 1. Check for @HasManualLogging annotation on method
        if (method.isAnnotationPresent(HasManualLogging.class)) {
            return true;
        }
        
        // 2. Check for @Slf4j annotation on class (most common in modern Spring Boot)
        if (loggingProperties.isSkipMethodsWithSlf4jAnnotation() && hasSlf4jAnnotation(targetClass)) {
            return true;
        }
        
        // 3. Check for manual Logger field declaration (traditional approach)
        if (loggingProperties.isSkipMethodsWithLoggerField() && hasLoggerField(targetClass)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Check if class is annotated with @Slf4j (Lombok logging)
     */
    private boolean hasSlf4jAnnotation(Class<?> targetClass) {
        // Check for various Slf4j annotation variants
        return Arrays.stream(targetClass.getAnnotations())
            .anyMatch(annotation -> {
                String annotationName = annotation.annotationType().getName();
                return annotationName.equals("lombok.extern.slf4j.Slf4j") ||
                       annotationName.equals("lombok.extern.java.Log") ||
                       annotationName.equals("lombok.extern.log4j.Log4j") ||
                       annotationName.equals("lombok.extern.log4j.Log4j2") ||
                       annotationName.contains("lombok.extern") && 
                       (annotationName.contains("Slf4j") || annotationName.contains("Log"));
            });
    }
    
    /**
     * Check if class has manual Logger field declaration
     */
    private boolean hasLoggerField(Class<?> targetClass) {
        Field[] fields = targetClass.getDeclaredFields();
        
        return Arrays.stream(fields)
            .anyMatch(field -> Logger.class.isAssignableFrom(field.getType()) ||
                             field.getType().getName().contains("Logger") ||
                             field.getName().toLowerCase().contains("log"));
    }
    
    /**
     * Log when manual logging is detected (for migration tracking)
     */
    private void logManualLoggingDetected(String className, String methodName) {
        String warningLevel = loggingProperties.getManualLoggingWarningLevel();
        String message = "Manual logging detected in {}.{} - skipping auto-logging";
        
        switch (warningLevel.toUpperCase()) {
            case "TRACE":
                logger.trace(message, className, methodName);
                break;
            case "DEBUG":
                logger.debug(message, className, methodName);
                break;
            case "INFO":
                logger.info(message, className, methodName);
                break;
            case "WARN":
                logger.warn(message, className, methodName);
                break;
            case "ERROR":
                logger.error(message, className, methodName);
                break;
            default:
                logger.debug(message, className, methodName);
        }
    }
}