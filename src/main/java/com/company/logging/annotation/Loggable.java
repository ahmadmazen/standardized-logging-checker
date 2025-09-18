package com.company.logging.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to enable standardized logging for methods or classes.
 * When applied to a method, only that method will be logged.
 * When applied to a class, all public methods in the class will be logged.
 * 
 * Usage examples:
 * 
 * @Loggable
 * public class MyService {
 *     // All public methods will be logged
 * }
 * 
 * public class MyService {
 *     @Loggable
 *     public void specificMethod() {
 *         // Only this method will be logged
 *     }
 * }
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Loggable {
    
    /**
     * Log level for the method execution logs.
     * Default is INFO.
     */
    LogLevel level() default LogLevel.INFO;
    
    /**
     * Whether to log method arguments.
     * Default is true.
     */
    boolean logArgs() default true;
    
    /**
     * Whether to log method return value.
     * Default is true.
     */
    boolean logResult() default true;
    
    /**
     * Whether to log execution time.
     * Default is true.
     */
    boolean logExecutionTime() default true;
    
    /**
     * Custom prefix for log messages.
     * If empty, uses class name.
     */
    String prefix() default "";
    
    /**
     * Maximum length for argument/result logging to prevent huge logs.
     * Default is 500 characters.
     */
    int maxLogLength() default 500;
    
    /**
     * Log level enumeration
     */
    enum LogLevel {
        TRACE, DEBUG, INFO, WARN, ERROR
    }
}