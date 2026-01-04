package com.readverse.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Fallback controller for handling unmapped requests
 * Provides helpful error messages for missing endpoints
 * 
 * @author Manish Singh Chouhan
 */
@RestController
@RequestMapping
public class SystemHealthController {
    
    /**
     * Health check endpoint
     * GET /health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", "ReadVerse");
        response.put("version", "2.0.0");
        response.put("message", "System is operational");
        return ResponseEntity.ok(response);
    }
    
    /**
     * API information endpoint
     * GET /info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "ReadVerse API");
        info.put("version", "2.0.0");
        info.put("description", "RESTful API for discovering, reviewing, and sharing literary masterpieces");
        info.put("author", "Manish Singh Chouhan");
        info.put("documentation", "/api/explorer");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("Authentication", "/auth");
        endpoints.put("Publications", "/publications");
        endpoints.put("Critiques", "/critiques");
        endpoints.put("Categories", "/categories");
        endpoints.put("Members", "/members");
        info.put("endpoints", endpoints);
        
        return ResponseEntity.ok(info);
    }
}
