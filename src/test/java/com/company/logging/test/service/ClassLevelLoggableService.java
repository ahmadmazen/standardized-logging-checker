package com.company.logging.test.service;

import com.company.logging.annotation.Loggable;
import org.springframework.stereotype.Service;

@Service
@Loggable(prefix = "ClassLevelService")
public class ClassLevelLoggableService {

    public String methodOne(String input) {
        return "Method one result: " + input;
    }

    public String methodTwo(int number) {
        return "Method two result: " + (number * 2);
    }

    public ComplexObject methodWithComplexObject(ComplexObject obj) {
        obj.setName("Modified " + obj.getName());
        return obj;
    }

    public static class ComplexObject {
        private String name;
        private int value;

        public ComplexObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}