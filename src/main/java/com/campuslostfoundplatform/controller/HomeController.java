package com.campuslostfoundplatform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/success")
    public ResponseEntity<String> successPage() {
        return ResponseEntity.ok("Login successful!");
    }

    @GetMapping("/error")
    public ResponseEntity<String> errorPage() {
        return ResponseEntity.status(401).body("Login failed!");
    }
}