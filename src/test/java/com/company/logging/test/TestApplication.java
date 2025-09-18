package com.company.logging.test;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.company.logging",
    "com.company.logging.test"
})
public class TestApplication {
    // Test application for running integration tests
}