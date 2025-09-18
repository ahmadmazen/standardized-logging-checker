# Standardized Logging Checker

A comprehensive Spring Boot library that enforces standardized logging across microservices using three complementary approaches: annotation-driven logging, automatic component logging, and compile-time validation.

## Table of Contents

- [Features](#features)
- [Quick Start](#quick-start)
- [Step-by-Step Setup Instructions](#step-by-step-setup-instructions)
- [Three Logging Approaches](#three-logging-approaches)
- [Configuration](#configuration)
- [Usage Examples](#usage-examples)
- [Testing](#testing)
- [Integration Guide](#integration-guide)
- [Troubleshooting](#troubleshooting)

## Features

### ✅ Three Enforcement Approaches
1. **Annotation-Driven**: Use `@Loggable` for explicit method/class logging
2. **Automatic Component Logging**: Auto-log all Spring components (@Service, @Controller, @Component)
3. **Compile-Time Validation**: Checkstyle rules to enforce logging standards

### ✅ Advanced Features
- Correlation ID tracking across method calls
- Configurable log levels and formats
- JSON serialization for complex objects
- Execution time tracking
- Exception logging
- Configurable argument/result truncation
- Getter/setter method filtering

### ✅ Production Ready
- Minimal performance overhead
- Comprehensive test coverage
- Flexible configuration options
- Easy integration with existing projects

## Quick Start

### 1. Add Dependency to Your Microservice

```xml
<dependency>
    <groupId>com.company.logging</groupId>
    <artifactId>standardized-logging-checker</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Configure (Optional)

```yaml
standardized:
  logging:
    enabled: true
    auto-log-components: true
    log-arguments: true
    log-results: true
```

### 3. Use in Your Code

```java
@Service
@Loggable
public class UserService {
    
    public User createUser(CreateUserRequest request) {
        // Your business logic here
        return new User(request.getName());
    }
}
```

That's it! Your service methods will now have standardized logging.

## Step-by-Step Setup Instructions

### Phase 1: Build the Library

#### Step 1: Clone and Build

```bash
git clone <repository-url>
cd standardized-logging-checker
mvn clean install
```

#### Step 2: Verify Build

```bash
mvn test
```

### Phase 2: Integrate with Your Microservice

#### Step 1: Add Maven Dependency

```xml
<dependency>
    <groupId>com.company.logging</groupId>
    <artifactId>standardized-logging-checker</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### Step 2: Configure Application Properties

```yaml
standardized:
  logging:
    enabled: true
    auto-log-components: true
    skip-getters-setters: true
    log-arguments: true
    log-results: true
    max-log-length: 500
```

#### Step 3: Enable ComponentScan (if needed)

```java
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.yourcompany",
    "com.company.logging"  // Include this if auto-configuration doesn't work
})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

## Three Logging Approaches

### Approach 1: Annotation-Driven Logging (`@Loggable`)

**When to Use**: When you want explicit control over which methods are logged.

```java
@Service
public class OrderService {
    
    @Loggable(level = LogLevel.INFO, logArgs = true, logResult = true)
    public Order createOrder(OrderRequest request) {
        // Business logic
        return new Order();
    }
    
    @Loggable(logArgs = false) // Don't log sensitive arguments
    public void processPayment(PaymentInfo payment) {
        // Payment processing
    }
}
```

**Class-Level Application**:
```java
@Service
@Loggable(prefix = "OrderService", maxLogLength = 200)
public class OrderService {
    // All public methods will be logged with custom prefix
}
```

### Approach 2: Automatic Component Logging

**When to Use**: When you want baseline logging across all components without developer intervention.

```java
@Service  // Automatically logged
public class UserService {
    
    public User findUser(Long id) {
        // Automatically logged with AUTO-ENTRY/AUTO-EXIT
        return userRepository.findById(id);
    }
    
    public String getName() {
        // Skipped if skip-getters-setters = true
        return "John";
    }
}
```

### Approach 3: Compile-Time Validation

**When to Use**: When you want to enforce logging standards for new code.

#### Enable Checkstyle Plugin

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.1</version>
    <configuration>
        <configLocation>checkstyle-logging-rules.xml</configLocation>
        <failsOnError>true</failsOnError>
    </configuration>
    <executions>
        <execution>
            <id>validate</id>
            <phase>validate</phase>
            <goals>
                <goal>check</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### Example Validation

```java
// This will trigger Checkstyle warning if no logging present
@Service
public class NewService {
    
    public void newMethod() {
        // CHECKSTYLE ERROR: No logging detected
        // Solution 1: Add @Loggable annotation
        // Solution 2: Add explicit logger.info() calls
        // Solution 3: Add comment // CHECKSTYLE:OFF: LoggingCheck
    }
}
```

## Configuration

### Complete Configuration Reference

```yaml
standardized:
  logging:
    # Master switch for the entire library
    enabled: true
    
    # Automatic logging for Spring components
    auto-log-components: true
    skip-getters-setters: true
    
    # What to log
    log-arguments: true
    log-results: true
    log-execution-time: true
    
    # Log formatting
    max-log-length: 500
    
    # Compile-time validation
    enable-compile-time-validation: false
    include-patterns:
      - ".*\\.service\\..*"
      - ".*\\.controller\\..*"
    exclude-patterns:
      - ".*Test.*"
      - ".*\\.test\\..*"
```

### Environment-Specific Configuration

**Development**:
```yaml
standardized:
  logging:
    auto-log-components: true
    log-arguments: true
    log-results: true
    max-log-length: 1000
```

**Production**:
```yaml
standardized:
  logging:
    auto-log-components: true
    log-arguments: false  # Avoid logging sensitive data
    log-results: false
    max-log-length: 200
```

## Usage Examples

### Example 1: E-commerce Order Service

```java
@Service
@Loggable(prefix = "OrderService")
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    public Order createOrder(CreateOrderRequest request) {
        // Automatically logged: entry, arguments, exit, result, execution time
        
        validateRequest(request);
        Order order = buildOrder(request);
        saveOrder(order);
        
        return order;
    }
    
    @Loggable(logArgs = false, logResult = false)
    public void processPayment(String orderId, PaymentInfo paymentInfo) {
        // Logged without sensitive payment details
        paymentProcessor.process(orderId, paymentInfo);
    }
    
    private void validateRequest(CreateOrderRequest request) {
        // Private method - not automatically logged
        if (request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain items");
        }
    }
}
```

### Example 2: REST Controller with Auto-Logging

```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    // All public methods automatically logged by ComponentLoggingAspect
    
    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        // AUTO-ENTRY/AUTO-EXIT logs with arguments and results
        User user = userService.findById(id);
        return ResponseEntity.ok(user);
    }
    
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request) {
        // Complex objects logged as JSON
        User user = userService.createUser(request);
        return ResponseEntity.ok(user);
    }
}
```

### Example 3: Custom Configuration Service

```java
@Service
public class ConfigurationService {
    
    @Loggable(level = LogLevel.DEBUG, maxLogLength = 100)
    public AppConfig loadConfiguration(String environment) {
        // Debug level logging with shorter log length
        return configLoader.load(environment);
    }
    
    @Loggable(logExecutionTime = false)
    public void refreshCache() {
        // Don't log execution time for this method
        cache.refresh();
    }
}
```

## Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test classes
mvn test -Dtest=AnnotationLoggingTest
mvn test -Dtest=ComponentLoggingTest
mvn test -Dtest=LoggingUtilTest

# Run tests with specific profile
mvn test -Dspring.profiles.active=test
```

### Test Categories

1. **Unit Tests**: Test individual components in isolation
2. **Integration Tests**: Test the complete logging flow
3. **Configuration Tests**: Test different configuration scenarios

### Writing Your Own Tests

```java
@SpringBootTest(classes = TestApplication.class)
@ExtendWith(OutputCaptureExtension.class)
public class MyServiceLoggingTest {

    @Autowired
    private MyService myService;

    @Test
    void testMethodLogging(CapturedOutput output) {
        myService.myMethod("test");
        
        assertThat(output.getOut()).contains("ENTRY");
        assertThat(output.getOut()).contains("myMethod");
        assertThat(output.getOut()).contains("EXIT");
    }
}
```

## Integration Guide

### Integrating with Existing Microservices

#### Step 1: Add the Dependency

```xml
<dependency>
    <groupId>com.company.logging</groupId>
    <artifactId>standardized-logging-checker</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### Step 2: Configure for Your Environment

Create `application-logging.yml`:
```yaml
standardized:
  logging:
    enabled: true
    auto-log-components: true
    max-log-length: 300  # Adjust based on your needs
```

#### Step 3: Gradual Migration Strategy

**Phase 1**: Enable with auto-logging only
```yaml
standardized:
  logging:
    auto-log-components: true
    enable-compile-time-validation: false
```

**Phase 2**: Add annotations to critical services
```java
@Service
@Loggable  // Add to important services
public class CriticalService {
    // ...
}
```

**Phase 3**: Enable compile-time validation for new code
```yaml
standardized:
  logging:
    enable-compile-time-validation: true
```

#### Step 4: Monitor and Tune

1. Check log volume and adjust `max-log-length`
2. Review performance impact
3. Configure exclude patterns for noisy methods
4. Set appropriate log levels

## Troubleshooting

### Common Issues and Solutions

#### 1. "Aspect not being applied"

**Problem**: Methods are not being logged despite configuration.

**Solutions**:
- Ensure AOP is enabled: `@EnableAspectJAutoProxy`
- Check if methods are public (AOP typically doesn't work on private methods)
- Verify the library is in the classpath
- Check Spring component scanning includes the logging package

```java
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.yourcompany",
    "com.company.logging"  // Include this
})
public class Application {
    // ...
}
```

#### 2. "NoSuchMethodError with Jackson"

**Problem**: JSON serialization fails with version conflicts.

**Solution**: Align Jackson versions in your `pom.xml`:
```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.15.2</version>
</dependency>
```

#### 3. "Too much log output"

**Problem**: Auto-logging generates excessive logs.

**Solutions**:
- Enable getter/setter skipping:
  ```yaml
  standardized.logging.skip-getters-setters: true
  ```
- Reduce log length:
  ```yaml
  standardized.logging.max-log-length: 100
  ```
- Disable argument/result logging:
  ```yaml
  standardized.logging.log-arguments: false
  standardized.logging.log-results: false
  ```

#### 4. "Checkstyle validation too strict"

**Problem**: Build fails due to strict logging validation.

**Solutions**:
- Disable validation temporarily:
  ```yaml
  standardized.logging.enable-compile-time-validation: false
  ```
- Add suppressions to legacy files:
  ```java
  // CHECKSTYLE:OFF: LoggingCheck
  public void legacyMethod() {
      // ...
  }
  // CHECKSTYLE:ON: LoggingCheck
  ```

#### 5. "Performance impact concerns"

**Problem**: Worried about logging overhead.

**Solutions**:
- Use conditional compilation:
  ```java
  @ConditionalOnProperty(
      prefix = "standardized.logging", 
      name = "enabled", 
      havingValue = "true"
  )
  ```
- Optimize log formatting:
  ```yaml
  standardized.logging.max-log-length: 50
  ```
- Use async logging in production

### Debug Configuration

Enable debug logging to troubleshoot:

```yaml
logging:
  level:
    com.company.logging: DEBUG
    org.springframework.aop: DEBUG
```

## Best Practices

### 1. Configuration Management
- Use environment-specific configurations
- Keep sensitive data out of logs in production
- Monitor log volume and performance

### 2. Security Considerations
- Never log passwords, tokens, or PII
- Use `logArgs = false` for sensitive methods
- Implement log sanitization for complex objects

### 3. Performance Optimization
- Set reasonable `max-log-length` values
- Use conditional logging for expensive operations
- Monitor memory usage with large object logging

### 4. Team Adoption
- Start with auto-logging enabled
- Gradually add `@Loggable` annotations
- Enable compile-time validation last
- Provide team training on configuration options

## Contributing

To contribute to this library:

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

### Development Setup

```bash
git clone <repository-url>
cd standardized-logging-checker
mvn clean install
```

## License

This project is licensed under the MIT License - see the LICENSE file for details.