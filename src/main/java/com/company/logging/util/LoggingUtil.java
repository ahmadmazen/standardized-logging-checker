package com.company.logging.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.UUID;

/**
 * Utility class for logging operations
 */
public class LoggingUtil {
    
    private static final String CORRELATION_ID_KEY = "correlationId";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Get existing correlation ID from MDC or generate a new one
     */
    public static String getOrGenerateCorrelationId() {
        String correlationId = MDC.get(CORRELATION_ID_KEY);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = generateCorrelationId();
            MDC.put(CORRELATION_ID_KEY, correlationId);
        }
        return correlationId;
    }
    
    /**
     * Generate a new correlation ID
     */
    public static String generateCorrelationId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
    
    /**
     * Set correlation ID in MDC
     */
    public static void setCorrelationId(String correlationId) {
        MDC.put(CORRELATION_ID_KEY, correlationId);
    }
    
    /**
     * Clear correlation ID from MDC
     */
    public static void clearCorrelationId() {
        MDC.remove(CORRELATION_ID_KEY);
    }
    
    /**
     * Format method arguments for logging
     */
    public static String formatArguments(Object[] args, int maxLength) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        
        try {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(formatObject(args[i]));
            }
            sb.append("]");
            
            String result = sb.toString();
            return truncateIfNecessary(result, maxLength);
        } catch (Exception e) {
            return "[Error formatting arguments: " + e.getMessage() + "]";
        }
    }
    
    /**
     * Format method result for logging
     */
    public static String formatResult(Object result, int maxLength) {
        if (result == null) {
            return "null";
        }
        
        try {
            String formatted = formatObject(result);
            return truncateIfNecessary(formatted, maxLength);
        } catch (Exception e) {
            return "[Error formatting result: " + e.getMessage() + "]";
        }
    }
    
    /**
     * Format a single object for logging
     */
    private static String formatObject(Object obj) {
        if (obj == null) {
            return "null";
        }
        
        // Handle primitive types and strings
        if (isPrimitiveOrWrapper(obj.getClass())) {
            return obj.toString();
        }
        
        if (obj instanceof String) {
            return "\"" + obj.toString() + "\"";
        }
        
        // Handle arrays
        if (obj.getClass().isArray()) {
            if (obj instanceof Object[]) {
                return Arrays.toString((Object[]) obj);
            } else if (obj instanceof byte[]) {
                return Arrays.toString((byte[]) obj);
            } else if (obj instanceof int[]) {
                return Arrays.toString((int[]) obj);
            } else if (obj instanceof long[]) {
                return Arrays.toString((long[]) obj);
            } else if (obj instanceof double[]) {
                return Arrays.toString((double[]) obj);
            } else if (obj instanceof float[]) {
                return Arrays.toString((float[]) obj);
            } else if (obj instanceof boolean[]) {
                return Arrays.toString((boolean[]) obj);
            } else if (obj instanceof char[]) {
                return Arrays.toString((char[]) obj);
            } else if (obj instanceof short[]) {
                return Arrays.toString((short[]) obj);
            }
        }
        
        // For complex objects, try to serialize to JSON for better readability
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            // Fall back to toString if JSON serialization fails
            return obj.toString();
        }
    }
    
    /**
     * Check if class is a primitive or wrapper type
     */
    private static boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
               clazz == Boolean.class ||
               clazz == Byte.class ||
               clazz == Character.class ||
               clazz == Short.class ||
               clazz == Integer.class ||
               clazz == Long.class ||
               clazz == Float.class ||
               clazz == Double.class;
    }
    
    /**
     * Truncate string if it exceeds maximum length
     */
    private static String truncateIfNecessary(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}