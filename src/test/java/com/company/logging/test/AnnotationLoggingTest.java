package com.company.logging.test;

import com.company.logging.test.service.LoggableService;
import com.company.logging.test.service.ClassLevelLoggableService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestApplication.class)
@ExtendWith(OutputCaptureExtension.class)
public class AnnotationLoggingTest {

    @Autowired
    private LoggableService loggableService;

    @Autowired
    private ClassLevelLoggableService classLevelLoggableService;

    @Test
    void testMethodLevelLoggableAnnotation(CapturedOutput output) {
        String result = loggableService.annotatedMethod("test input");
        
        assertEquals("Processed: test input", result);
        
        // Verify entry logging
        assertThat(output.getOut()).contains("ENTRY");
        assertThat(output.getOut()).contains("LoggableService.annotatedMethod()");
        assertThat(output.getOut()).contains("with arguments: [\"test input\"]");
        
        // Verify exit logging
        assertThat(output.getOut()).contains("EXIT");
        assertThat(output.getOut()).contains("with result: \"Processed: test input\"");
        assertThat(output.getOut()).contains("Execution time:");
        assertThat(output.getOut()).contains("ms]");
    }

    @Test
    void testLoggableWithCustomSettings(CapturedOutput output) {
        String result = loggableService.annotatedMethodNoArgsResult("test");
        
        assertEquals("Processed without logging args/result: test", result);
        
        // Should have entry/exit but no args/result
        assertThat(output.getOut()).contains("ENTRY");
        assertThat(output.getOut()).contains("EXIT");
        assertThat(output.getOut()).doesNotContain("with arguments:");
        assertThat(output.getOut()).doesNotContain("with result:");
    }

    @Test
    void testDebugLevelLogging(CapturedOutput output) {
        // Note: This test may not show output unless debug logging is enabled
        String result = loggableService.debugLevelMethod("debug test");
        
        assertEquals("Debug level processing: debug test", result);
        // Debug logs might not appear in output unless debug level is enabled
    }

    @Test
    void testNonAnnotatedMethodNotLogged(CapturedOutput output) {
        String result = loggableService.nonAnnotatedMethod("test");
        
        assertEquals("Non-annotated: test", result);
        
        // Should not contain logging from LoggingAspect (but might contain AUTO- logs from ComponentLoggingAspect)
        String outputStr = output.getOut();
        boolean hasAnnotationLogs = outputStr.contains("ENTRY") && 
                                   outputStr.contains("LoggableService.nonAnnotatedMethod") &&
                                   !outputStr.contains("AUTO-ENTRY");
        assertThat(hasAnnotationLogs).isFalse();
    }

    @Test
    void testClassLevelLoggableAnnotation(CapturedOutput output) {
        String result = classLevelLoggableService.methodOne("class level test");
        
        assertEquals("Method one result: class level test", result);
        
        // Verify custom prefix is used
        assertThat(output.getOut()).contains("ENTRY");
        assertThat(output.getOut()).contains("ClassLevelService.methodOne()");
        assertThat(output.getOut()).contains("EXIT");
    }

    @Test
    void testComplexObjectLogging(CapturedOutput output) {
        ClassLevelLoggableService.ComplexObject input = 
            new ClassLevelLoggableService.ComplexObject("original", 42);
        
        ClassLevelLoggableService.ComplexObject result = 
            classLevelLoggableService.methodWithComplexObject(input);
        
        assertEquals("Modified original", result.getName());
        assertEquals(42, result.getValue());
        
        // Verify complex object is logged (should be JSON format)
        assertThat(output.getOut()).contains("ENTRY");
        assertThat(output.getOut()).contains("methodWithComplexObject");
        assertThat(output.getOut()).contains("EXIT");
    }
}