package com.company.logging.test;

import com.company.logging.util.LoggingUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class LoggingUtilTest {

    @AfterEach
    void cleanup() {
        LoggingUtil.clearCorrelationId();
    }

    @Test
    void testCorrelationIdGeneration() {
        String correlationId = LoggingUtil.getOrGenerateCorrelationId();
        
        assertNotNull(correlationId);
        assertThat(correlationId).hasSize(8);
        
        // Should return the same ID on subsequent calls
        String secondCall = LoggingUtil.getOrGenerateCorrelationId();
        assertEquals(correlationId, secondCall);
    }

    @Test
    void testSetCorrelationId() {
        String customId = "custom123";
        LoggingUtil.setCorrelationId(customId);
        
        String retrieved = LoggingUtil.getOrGenerateCorrelationId();
        assertEquals(customId, retrieved);
        
        // Verify it's in MDC
        assertEquals(customId, MDC.get("correlationId"));
    }

    @Test
    void testClearCorrelationId() {
        LoggingUtil.setCorrelationId("test123");
        assertNotNull(MDC.get("correlationId"));
        
        LoggingUtil.clearCorrelationId();
        assertNull(MDC.get("correlationId"));
        
        // Next call should generate new ID
        String newId = LoggingUtil.getOrGenerateCorrelationId();
        assertNotEquals("test123", newId);
    }

    @Test
    void testFormatArgumentsEmpty() {
        String result = LoggingUtil.formatArguments(null, 100);
        assertEquals("[]", result);
        
        result = LoggingUtil.formatArguments(new Object[0], 100);
        assertEquals("[]", result);
    }

    @Test
    void testFormatArgumentsPrimitive() {
        Object[] args = {"hello", 42, true, 3.14};
        String result = LoggingUtil.formatArguments(args, 1000);
        
        assertEquals("[\"hello\", 42, true, 3.14]", result);
    }

    @Test
    void testFormatArgumentsComplex() {
        TestObject obj = new TestObject("test", 123);
        Object[] args = {obj};
        String result = LoggingUtil.formatArguments(args, 1000);
        
        // Should contain JSON representation
        assertThat(result).contains("\"name\":\"test\"");
        assertThat(result).contains("\"value\":123");
    }

    @Test
    void testFormatArgumentsArray() {
        int[] intArray = {1, 2, 3};
        String[] stringArray = {"a", "b", "c"};
        Object[] args = {intArray, stringArray};
        
        String result = LoggingUtil.formatArguments(args, 1000);
        
        assertThat(result).contains("[1, 2, 3]");
        assertThat(result).contains("[a, b, c]");
    }

    @Test
    void testFormatArgumentsTruncation() {
        String longString = "a".repeat(100);
        Object[] args = {longString};
        
        String result = LoggingUtil.formatArguments(args, 50);
        
        assertThat(result).hasSizeLessThanOrEqualTo(50);
        assertThat(result).endsWith("...");
    }

    @Test
    void testFormatResultNull() {
        String result = LoggingUtil.formatResult(null, 100);
        assertEquals("null", result);
    }

    @Test
    void testFormatResultPrimitive() {
        String result = LoggingUtil.formatResult("test string", 100);
        assertEquals("\"test string\"", result);
        
        result = LoggingUtil.formatResult(42, 100);
        assertEquals("42", result);
    }

    @Test
    void testFormatResultComplex() {
        TestObject obj = new TestObject("result", 456);
        String result = LoggingUtil.formatResult(obj, 1000);
        
        assertThat(result).contains("\"name\":\"result\"");
        assertThat(result).contains("\"value\":456");
    }

    @Test
    void testFormatResultTruncation() {
        TestObject obj = new TestObject("very long name ".repeat(10), 999);
        String result = LoggingUtil.formatResult(obj, 50);
        
        assertThat(result).hasSizeLessThanOrEqualTo(50);
        assertThat(result).endsWith("...");
    }

    // Test helper class
    private static class TestObject {
        private String name;
        private int value;

        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}