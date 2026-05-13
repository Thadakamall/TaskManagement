package com.TaskManageMent0.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.IssueComment;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Repository.IssueCommentRepository;
import com.TaskManageMent0.Repository.IssueRepository;

@Service
public class IntegrationService {

    @Autowired
    private IssueRepository issueRepo;

    @Autowired
    private IssueCommentRepository commentRepo;

    // Pattern matches issue keys like PROJ-123
    private static final String ISSUE_KEY_REGEX = "([A-Z]+-\\d+)";

    // -------- GitHub Commit --------
    public void handelCommitMessage(String msg, String author) {
        Matcher matcher = Pattern.compile(ISSUE_KEY_REGEX).matcher(msg);
        if (matcher.find()) {
            String issueKey = matcher.group(1);
            Long issueId = extractId(issueKey);
            updateStatus(issueId, IssueStatus.DONE, author);
            addComment(issueId, author, "Closed via commit: " + msg);
        }
    }

    // -------- GitHub Pull Request --------
    public void handlePullingRequest(String title, String author) {
        Matcher matcher = Pattern.compile(ISSUE_KEY_REGEX).matcher(title);
        if (matcher.find()) {
            String issueKey = matcher.group(1);
            Long issueId = extractId(issueKey);
            updateStatus(issueId, IssueStatus.IN_PROCRESS, author);
            addComment(issueId, author, "Pull request opened: " + title);
        }
    }

    // -------- GitHub Event Dispatcher --------
    public void processGithubEvent(String event, Map<String, Object> payload) {
        if ("PUSH".equalsIgnoreCase(event)) {
            handlePushCode(payload);
        } else if ("PULL_REQUEST".equalsIgnoreCase(event)) {
            handlePullRequest(payload);
        }
    }

    private void handlePushCode(Map<String, Object> payload) {
        Object commitObj = payload.get("commits");
        if (!(commitObj instanceof List)) return;

        List<?> commits = (List<?>) commitObj;
        for (Object obj : commits) {
            if (!(obj instanceof Map)) continue;
            Map<String, Object> commit = (Map<String, Object>) obj;
            String message = (String) commit.get("message");
            Map<String, Object> authorMap = (Map<String, Object>) commit.get("author");
            String author = authorMap != null ? (String) authorMap.get("name") : "Unknown";
            handelCommitMessage(message, author);
        }
    }

    private void handlePullRequest(Map<String, Object> payload) {
        Map<String, Object> pr = (Map<String, Object>) payload.get("pull_request");
        if (pr == null) return;
        String title = (String) pr.get("title");
        Map<String, Object> user = (Map<String, Object>) pr.get("user");
        String author = user != null ? (String) user.get("login") : "unknown";
        handlePullingRequest(title, author);
    }

    // -------- Jenkins Events --------
    public void processJenkinEvents(Map<String, Object> body) {
        String jobName = (String) body.get("name");
        String result = (String) body.get("result");
        String log = (String) body.get("log");

        String issueKey = extractIssueKey(jobName);
        if (issueKey == null) return;

        Long issueId = extractId(issueKey);

        if ("FAILURE".equalsIgnoreCase(result)) {
            addComment(issueId, "Jenkins", "Build FAILED\n------ LOG ------\n" + log + "\n------ LOG END ------");
        } else if ("SUCCESS".equalsIgnoreCase(result)) {
            addComment(issueId, "Jenkins", "Build SUCCESSFUL");
            updateStatus(issueId, IssueStatus.IN_REVIEW, "Jenkins");
        }
    }

    // -------- Docker Events --------
    public void proceesDockerEvent(Map<String, Object> payload) {
        String status = (String) payload.get("status");
        String image = (String) payload.get("from");

        Map<String, Object> actor = (Map<String, Object>) payload.get("Actor");
        Map<String, Object> attributes = actor != null ? (Map<String, Object>) actor.get("Attribute") : null;

        String containerName = attributes != null ? (String) attributes.get("Name") : "";
        String imageName = attributes != null ? (String) attributes.get("image") : image;

        String issueKey = extractIssueKey(containerName + " " + imageName);
        if (issueKey == null) {
            System.out.println("No issue key found in docker payload");
            return;
        }

        Long issueId = extractId(issueKey);

        switch (status.toLowerCase()) {
            case "start":
                updateStatus(issueId, IssueStatus.DEPLOYMENT, "Docker");
                addComment(issueId, "Docker", "Container started | Image: " + imageName);
                break;
            case "die":
                updateStatus(issueId, IssueStatus.BLOCKS, "Docker");
                addComment(issueId, "Docker", "Container crashed | Image: " + imageName);
                break;
            case "pull":
                addComment(issueId, "Docker", "Image pulled: " + imageName);
                break;
            case "build":
                addComment(issueId, "Docker", "Docker image built: " + imageName);
                break;
            default:
                addComment(issueId, "Docker", "Docker event: " + status + " | Image: " + imageName);
        }
    }

    // -------- Helpers --------
    private String extractIssueKey(String text) {
        if (text == null) return null;
        Matcher matcher = Pattern.compile(ISSUE_KEY_REGEX).matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    // Fixed: issue key format is PROJ-123 so split on "-" not "_"
    private Long extractId(String issueKey) {
        String[] parts = issueKey.split("-");
        return Long.parseLong(parts[parts.length - 1]);
    }

    private void updateStatus(Long issueId, IssueStatus status, String performedBy) {
        issueRepo.findById(issueId).ifPresent(issue -> {
            issue.setIssueStatus(status);
            issueRepo.save(issue);
        });
    }

    private void addComment(Long issueId, String author, String body) {
        issueRepo.findById(issueId).ifPresent(issue -> {
            IssueComment comment = new IssueComment();
            comment.setIssueId(issueId);
            comment.setAuthor(author);
            comment.setBody(body);
            commentRepo.save(comment);
        });
    }
}
