package com.example.jwt.web;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/api/hello")
    public String hello(Principal principal) {
        return "Hello " + principal.getName();
    }

    @GetMapping("/api/admin/dashboard")
    public String admin() {
        return "Welcome, admin";
    }
}
