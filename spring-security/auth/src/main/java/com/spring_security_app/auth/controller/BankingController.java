package com.spring_security_app.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BankingController {

    @GetMapping("/public")
    public String publicApi() {
        return "Welcome to Banking Application";
    }

    @GetMapping("/account")
    public String account() {
        return "Your account balance is Rs. 50000";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "Welcome Admin";
    }
}