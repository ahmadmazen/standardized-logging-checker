package com.company.logging.test;

import com.company.logging.test.service.AutoLoggedService;
import com.company.logging.test.controller.AutoLoggedController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestApplication.class, 
    properties = {
        "standardized.logging.auto-log-components=true",
        "standardized.logging.skip-getters-setters=true",
        "standardized.logging.log-arguments=true",
        "standardized.logging.log-results=true"
    })
@ExtendWith(OutputCaptureExtension.class)
public class ComponentLoggingTest {

    @Autowired
    private AutoLoggedService autoLoggedService;

    @Autowired
    private AutoLoggedController autoLoggedController;

    @Test
    void testAutoLoggedServiceMethod(CapturedOutput output) {
        String result = autoLoggedService.performAction();
        
        assertEquals("Action performed", result);
        
        // Verify automatic logging
        assertThat(output.getOut()).contains("AUTO-ENTRY");
        assertThat(output.getOut()).contains("AutoLoggedService.performAction()");
        assertThat(output.getOut()).contains("with arguments: []");
        
        assertThat(output.getOut()).contains("AUTO-EXIT");
        assertThat(output.getOut()).contains("with result: \"Action performed\"");
        assertThat(output.getOut()).contains("ms]");
    }

    @Test
    void testAutoLoggedServiceException(CapturedOutput output) {
        assertThrows(RuntimeException.class, () -> {
            autoLoggedService.performActionWithException();
        });
        
        // Verify exception logging
        assertThat(output.getOut()).contains("AUTO-ENTRY");
        assertThat(output.getOut()).contains("AUTO-EXCEPTION");
        assertThat(output.getOut()).contains("AutoLoggedService.performActionWithException()");
        assertThat(output.getOut()).contains("threw exception: Test exception");
    }

    @Test
    void testVoidMethodLogging(CapturedOutput output) {
        autoLoggedService.voidMethod();
        
        // Verify void method logging
        assertThat(output.getOut()).contains("AUTO-ENTRY");
        assertThat(output.getOut()).contains("AutoLoggedService.voidMethod()");
        assertThat(output.getOut()).contains("AUTO-EXIT");
        assertThat(output.getOut()).contains("with result: null");
    }

    @Test
    void testGetterSetterSkipping(CapturedOutput output) {
        // Clear any previous output
        output.getOut();
        
        // Call getter and setter
        String name = autoLoggedService.getName();
        autoLoggedService.setName("test name");
        
        assertEquals("Test Name", name);
        
        // Verify getters/setters are not logged when skipGettersSetters is true
        String outputStr = output.getOut();
        boolean hasGetterSetterLogs = outputStr.contains("AUTO-ENTRY") && 
                                     (outputStr.contains("getName") || outputStr.contains("setName"));
        assertThat(hasGetterSetterLogs).isFalse();
    }

    @Test
    void testControllerAutoLogging(CapturedOutput output) {
        String result = autoLoggedController.testEndpoint("123");
        
        assertEquals("Response for ID: 123", result);
        
        // Verify controller method logging
        assertThat(output.getOut()).contains("AUTO-ENTRY");
        assertThat(output.getOut()).contains("AutoLoggedController.testEndpoint()");
        assertThat(output.getOut()).contains("with arguments: [\"123\"]");
        
        assertThat(output.getOut()).contains("AUTO-EXIT");
        assertThat(output.getOut()).contains("with result: \"Response for ID: 123\"");
    }

    @Test
    void testComplexObjectAutoLogging(CapturedOutput output) {
        AutoLoggedController.ComplexRequest request = 
            new AutoLoggedController.ComplexRequest("test data");
        
        AutoLoggedController.ComplexResponse response = 
            autoLoggedController.complexEndpoint(request);
        
        assertEquals("Processed: test data", response.getResult());
        
        // Verify complex object logging (should be JSON serialized)
        assertThat(output.getOut()).contains("AUTO-ENTRY");
        assertThat(output.getOut()).contains("complexEndpoint");
        assertThat(output.getOut()).contains("AUTO-EXIT");
        
        // Should contain JSON representation of objects
        String outputStr = output.getOut();
        boolean hasJsonLogging = outputStr.contains("{") && outputStr.contains("}");
        assertThat(hasJsonLogging).isTrue();
    }
}

// Test with auto-logging disabled
@SpringBootTest(classes = TestApplication.class, 
    properties = {
        "standardized.logging.auto-log-components=false"
    })
@ExtendWith(OutputCaptureExtension.class)
class ComponentLoggingDisabledTest {

    @Autowired
    private AutoLoggedService autoLoggedService;

    @Test
    void testAutoLoggingDisabled(CapturedOutput output) {
        String result = autoLoggedService.performAction();
        
        assertEquals("Action performed", result);
        
        // Verify no automatic logging when disabled
        assertThat(output.getOut()).doesNotContain("AUTO-ENTRY");
        assertThat(output.getOut()).doesNotContain("AUTO-EXIT");
    }
}