package com.company.logging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the logging starter
 */
@Component
@ConfigurationProperties(prefix = "standardized.logging")
public class LoggingProperties {
    
    /**
     * Enable or disable the entire logging starter
     */
    private boolean enabled = true;
    
    /**
     * Enable automatic logging for Spring components (@Component, @Service, @Controller, @Repository)
     */
    private boolean autoLogComponents = true;
    
    /**
     * Skip getter/setter methods in automatic logging
     */
    private boolean skipGettersSetters = true;
    
    /**
     * Log method arguments
     */
    private boolean logArguments = true;
    
    /**
     * Log method results
     */
    private boolean logResults = true;
    
    /**
     * Log execution time
     */
    private boolean logExecutionTime = true;
    
    /**
     * Maximum length for logged arguments and results
     */
    private int maxLogLength = 500;
    
    /**
     * Enable compile-time logging validation
     */
    private boolean enableCompileTimeValidation = false;
    
    /**
     * Patterns to include in compile-time validation (regex)
     */
    private String[] includePatterns = {".*\\.service\\..*", ".*\\.controller\\..*"};
    
    /**
     * Patterns to exclude from compile-time validation (regex)
     */
    private String[] excludePatterns = {".*Test.*", ".*\\.test\\..*"};

    // === Advanced Auto-Logging Control ===
    
    /**
     * Skip methods in classes that already have a Logger field or @Slf4j annotation
     * (indicates existing manual logging)
     */
    private boolean skipMethodsWithLoggerField = true;
    
    /**
     * Skip methods in classes annotated with Lombok @Slf4j or similar logging annotations
     * (indicates existing manual logging via Lombok)
     */
    private boolean skipMethodsWithSlf4jAnnotation = true;
    
    /**
     * Method name patterns to exclude from auto-logging (supports wildcards)
     * Default excludes getters/setters and common utility methods
     */
    private String[] excludeMethodPatterns = {"get*", "set*", "is*", "has*", "toString", "hashCode", "equals"};
    
    /**
     * Class name patterns to exclude from auto-logging (supports wildcards)
     * Useful for excluding legacy or third-party classes
     */
    private String[] excludeClassPatterns = {"*Legacy*", "*Old*", "*Deprecated*"};
    
    /**
     * Package patterns to INCLUDE in auto-logging (supports wildcards)
     * If specified, only classes in these packages will be auto-logged
     * Leave empty to include all packages (subject to excludes)
     */
    private String[] includePackages = {};
    
    /**
     * Package patterns to EXCLUDE from auto-logging (supports wildcards)
     * These packages will be skipped entirely
     */
    private String[] excludePackages = {"*.test.*", "*.legacy.*", "*.deprecated.*"};
    
    /**
     * Enable smart detection of manual logging
     * When true, methods with @HasManualLogging or in classes with Logger fields
     * will be skipped to avoid duplicate logging
     */
    private boolean enableManualLoggingDetection = true;
    
    /**
     * Log level for migration warnings when manual logging is detected
     */
    private String manualLoggingWarningLevel = "DEBUG";

    // Getters and setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAutoLogComponents() {
        return autoLogComponents;
    }

    public void setAutoLogComponents(boolean autoLogComponents) {
        this.autoLogComponents = autoLogComponents;
    }

    public boolean isSkipGettersSetters() {
        return skipGettersSetters;
    }

    public void setSkipGettersSetters(boolean skipGettersSetters) {
        this.skipGettersSetters = skipGettersSetters;
    }

    public boolean isLogArguments() {
        return logArguments;
    }

    public void setLogArguments(boolean logArguments) {
        this.logArguments = logArguments;
    }

    public boolean isLogResults() {
        return logResults;
    }

    public void setLogResults(boolean logResults) {
        this.logResults = logResults;
    }

    public boolean isLogExecutionTime() {
        return logExecutionTime;
    }

    public void setLogExecutionTime(boolean logExecutionTime) {
        this.logExecutionTime = logExecutionTime;
    }

    public int getMaxLogLength() {
        return maxLogLength;
    }

    public void setMaxLogLength(int maxLogLength) {
        this.maxLogLength = maxLogLength;
    }

    public boolean isEnableCompileTimeValidation() {
        return enableCompileTimeValidation;
    }

    public void setEnableCompileTimeValidation(boolean enableCompileTimeValidation) {
        this.enableCompileTimeValidation = enableCompileTimeValidation;
    }

    public String[] getIncludePatterns() {
        return includePatterns;
    }

    public void setIncludePatterns(String[] includePatterns) {
        this.includePatterns = includePatterns;
    }

    public String[] getExcludePatterns() {
        return excludePatterns;
    }

    public void setExcludePatterns(String[] excludePatterns) {
        this.excludePatterns = excludePatterns;
    }

    // === New Getters and Setters for Advanced Auto-Logging Control ===
    
    public boolean isSkipMethodsWithLoggerField() {
        return skipMethodsWithLoggerField;
    }

    public void setSkipMethodsWithLoggerField(boolean skipMethodsWithLoggerField) {
        this.skipMethodsWithLoggerField = skipMethodsWithLoggerField;
    }

    public boolean isSkipMethodsWithSlf4jAnnotation() {
        return skipMethodsWithSlf4jAnnotation;
    }

    public void setSkipMethodsWithSlf4jAnnotation(boolean skipMethodsWithSlf4jAnnotation) {
        this.skipMethodsWithSlf4jAnnotation = skipMethodsWithSlf4jAnnotation;
    }

    public String[] getExcludeMethodPatterns() {
        return excludeMethodPatterns;
    }

    public void setExcludeMethodPatterns(String[] excludeMethodPatterns) {
        this.excludeMethodPatterns = excludeMethodPatterns;
    }

    public String[] getExcludeClassPatterns() {
        return excludeClassPatterns;
    }

    public void setExcludeClassPatterns(String[] excludeClassPatterns) {
        this.excludeClassPatterns = excludeClassPatterns;
    }

    public String[] getIncludePackages() {
        return includePackages;
    }

    public void setIncludePackages(String[] includePackages) {
        this.includePackages = includePackages;
    }

    public String[] getExcludePackages() {
        return excludePackages;
    }

    public void setExcludePackages(String[] excludePackages) {
        this.excludePackages = excludePackages;
    }

    public boolean isEnableManualLoggingDetection() {
        return enableManualLoggingDetection;
    }

    public void setEnableManualLoggingDetection(boolean enableManualLoggingDetection) {
        this.enableManualLoggingDetection = enableManualLoggingDetection;
    }

    public String getManualLoggingWarningLevel() {
        return manualLoggingWarningLevel;
    }

    public void setManualLoggingWarningLevel(String manualLoggingWarningLevel) {
        this.manualLoggingWarningLevel = manualLoggingWarningLevel;
    }
}