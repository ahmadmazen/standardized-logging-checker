package com.company.logging.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods that already have manual logging implemented.
 * When applied, the ComponentLoggingAspect will skip automatic logging
 * for this method to avoid duplicate log entries.
 * 
 * This is designed for gradual migration scenarios where you want to 
 * transition from manual logging to automatic logging over time.
 * 
 * Usage example:
 * 
 * @Service
 * public class OrderService {
 *     private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
 *     
 *     @HasManualLogging
 *     public Order createOrder(OrderRequest request) {
 *         logger.info("Creating order for customer: {}", request.getCustomerId());
 *         // ... business logic with manual logging
 *         return order;
 *     }
 *     
 *     // This method will get automatic logging since no @HasManualLogging
 *     public void cancelOrder(Long orderId) {
 *         // No manual logging - auto-logging will apply
 *     }
 * }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface HasManualLogging {
    
    /**
     * Optional description of the manual logging approach used.
     * Helpful for tracking migration progress.
     */
    String value() default "This method has existing manual logging";
    
    /**
     * Optional flag to indicate if this is temporary during migration.
     * Default is true, meaning this annotation should be removed eventually.
     */
    boolean temporary() default true;
    
    /**
     * Optional migration priority (1-5, where 1 is highest priority to migrate).
     * Useful for planning migration phases.
     */
    int migrationPriority() default 3;
}