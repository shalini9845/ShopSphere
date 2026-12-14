package com.shopsphere.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/test/protected")
    public String protectedTest() {
        return "JWT authentication successful! Protected API accessed.";
    }

    @GetMapping("/api/test/exception")
    public String testUnexpectedException() {
        throw new IllegalStateException("Testing unexpected exception");
    }
}
