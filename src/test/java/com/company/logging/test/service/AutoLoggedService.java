package com.company.logging.test.service;

import org.springframework.stereotype.Service;

@Service
public class AutoLoggedService {

    public String performAction() {
        return "Action performed";
    }

    public String performActionWithException() {
        throw new RuntimeException("Test exception");
    }

    public void voidMethod() {
        // Does nothing, tests void return logging
    }

    // This should be skipped if skipGettersSetters is true
    public String getName() {
        return "Test Name";
    }

    // This should be skipped if skipGettersSetters is true
    public void setName(String name) {
        // Setter logic
    }
}