package com.TaskManageMent0.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.TaskManageMent0.Service.IntegrationService;

@RestController
@RequestMapping("/api/integration")
public class IntegrationController {

    @Autowired
    private IntegrationService integrationService;

    @PostMapping("/github")
    public ResponseEntity<?> processGithubEvent(
            @RequestHeader("GitHub-Event") String event,
            @RequestBody Map<String, Object> payload) {
        System.out.println("GitHub Event Received: " + event);
        integrationService.processGithubEvent(event.toUpperCase(), payload);
        return ResponseEntity.ok("GitHub Event Processed successfully");
    }

    @PostMapping("/jenkins")
    public ResponseEntity<?> processJenkinsEvent(@RequestBody Map<String, Object> payload) {
        System.out.println("Jenkins Event Received");
        integrationService.processJenkinEvents(payload);
        return ResponseEntity.ok("Jenkins Event Processed Successfully");
    }

    @PostMapping("/docker")
    public ResponseEntity<?> processDockerEvent(@RequestBody Map<String, Object> payload) {
        System.out.println("Docker Event Received");
        integrationService.proceesDockerEvent(payload);
        return ResponseEntity.ok("Docker Event Processed Successfully");
    }

    @PostMapping("/commit")
    public ResponseEntity<?> handleCommit(
            @RequestParam String message,
            @RequestParam String author) {
        integrationService.handelCommitMessage(message, author);
        return ResponseEntity.ok("Commit processed");
    }

    @PostMapping("/pullRequest")
    public ResponseEntity<?> handlePR(
            @RequestParam String title,
            @RequestParam String author) {
        integrationService.handlePullingRequest(title, author);
        return ResponseEntity.ok("PR Processed");
    }
}
