package com.TaskManageMent0.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.IssueComment;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Service.IssueService;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    @Autowired
    private IssueService issueService;

    @PostMapping
    public ResponseEntity<Issue> createIssue(@RequestBody Issue issue) {
        return ResponseEntity.ok(issueService.createIssue(issue));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Issue> getIssueById(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.getIssueById(id));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Issue>> getIssuesByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(issueService.getIssuesByProject(projectId));
    }

    @GetMapping("/sprint/{sprintId}")
    public ResponseEntity<List<Issue>> getIssuesBySprint(@PathVariable Long sprintId) {
        return ResponseEntity.ok(issueService.getIssuesBySprint(sprintId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Issue> updateIssue(@PathVariable Long id, @RequestBody Issue issue) {
        return ResponseEntity.ok(issueService.updateIssue(id, issue));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIssue(@PathVariable Long id) {
        issueService.deleteIssue(id);
        return ResponseEntity.ok("Issue deleted");
    }

    // Update status
    @PutMapping("/{id}/status")
    public ResponseEntity<Issue> updateStatus(
            @PathVariable Long id,
            @RequestParam IssueStatus issueStatus,
            @RequestParam String performedBy) {
        return ResponseEntity.ok(issueService.updateStatus(id, issueStatus, performedBy));
    }

    // Add comment
    @PostMapping("/{id}/commit")
    public ResponseEntity<IssueComment> addComment(
            @PathVariable Long id,
            @RequestParam String author,
            @RequestParam String body) {
        return ResponseEntity.ok(issueService.addComment(id, author, body));
    }

    // Get comments
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<IssueComment>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.getComments(id));
    }

    // Assign issue
    @PutMapping("/{id}/assign")
    public ResponseEntity<Issue> assignIssue(@PathVariable Long id, @RequestParam String assigneeEmail) {
        return ResponseEntity.ok(issueService.assignIssue(id, assigneeEmail));
    }
}
