package com.company.logging.test.service;

import com.company.logging.annotation.Loggable;
import org.springframework.stereotype.Service;

@Service
public class LoggableService {

    @Loggable
    public String annotatedMethod(String input) {
        return "Processed: " + input;
    }

    @Loggable(logArgs = false, logResult = false)
    public String annotatedMethodNoArgsResult(String input) {
        return "Processed without logging args/result: " + input;
    }

    @Loggable(level = Loggable.LogLevel.DEBUG, maxLogLength = 50)
    public String debugLevelMethod(String input) {
        return "Debug level processing: " + input;
    }

    // Method without annotation - should not be logged by LoggingAspect
    public String nonAnnotatedMethod(String input) {
        return "Non-annotated: " + input;
    }
}