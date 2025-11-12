package com.dsi.aiagent.controller;

import com.dsi.aiagent.service.AiAgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private AiAgentService aiAgentService;

    @GetMapping("/hello")
    public String testHello() {
        return "Backend is running!";
    }

    @PostMapping("/chat")
    public String testChat(@RequestBody String message) {
        try {
            return aiAgentService.chat(message);
        } catch (Exception e) {
            return "Erreur: " + e.getMessage();
        }
    }
}
