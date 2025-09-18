package com.company.logging.config;

import com.company.logging.aspect.ComponentLoggingAspect;
import com.company.logging.aspect.LoggingAspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Auto-configuration for the standardized logging starter
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "standardized.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
@EnableConfigurationProperties(LoggingProperties.class)
@EnableAspectJAutoProxy
public class LoggingAutoConfiguration {

    /**
     * Bean for the @Loggable annotation aspect
     */
    @Bean
    @ConditionalOnProperty(prefix = "standardized.logging", name = "enabled", havingValue = "true", matchIfMissing = true)
    public LoggingAspect loggingAspect() {
        return new LoggingAspect();
    }

    /**
     * Bean for the automatic component logging aspect
     */
    @Bean
    @ConditionalOnProperty(prefix = "standardized.logging", name = "auto-log-components", havingValue = "true", matchIfMissing = true)
    public ComponentLoggingAspect componentLoggingAspect() {
        return new ComponentLoggingAspect();
    }
}