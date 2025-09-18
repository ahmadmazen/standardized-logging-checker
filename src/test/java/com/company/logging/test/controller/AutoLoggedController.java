package com.company.logging.test.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AutoLoggedController {

    @GetMapping("/test/{id}")
    @ResponseBody
    public String testEndpoint(@PathVariable String id) {
        return "Response for ID: " + id;
    }

    @GetMapping("/complex")
    @ResponseBody
    public ComplexResponse complexEndpoint(@RequestBody ComplexRequest request) {
        return new ComplexResponse("Processed: " + request.getData());
    }

    public static class ComplexRequest {
        private String data;
        
        public ComplexRequest() {}
        public ComplexRequest(String data) { this.data = data; }
        
        public String getData() { return data; }
        public void setData(String data) { this.data = data; }
    }

    public static class ComplexResponse {
        private String result;
        
        public ComplexResponse() {}
        public ComplexResponse(String result) { this.result = result; }
        
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
    }
}