package com.TaskManageMent0.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.IssueComment;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Repository.IssueCommentRepository;
import com.TaskManageMent0.Repository.IssueRepository;

@Service
public class IssueService {

    @Autowired
    private IssueRepository issueRepo;

    @Autowired
    private IssueCommentRepository commentRepo;

    // -------- CRUD --------

    public Issue createIssue(Issue issue) {
        return issueRepo.save(issue);
    }

    public Issue getIssueById(Long id) {
        return issueRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));
    }

    public List<Issue> getIssuesByProject(Long projectId) {
        return issueRepo.findByProjectId(projectId);
    }

    public List<Issue> getIssuesBySprint(Long sprintId) {
        return issueRepo.findBySprintId(sprintId);
    }

    public Issue updateIssue(Long id, Issue updated) {
        Issue existing = getIssueById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setAssigneeEmail(updated.getAssigneeEmail());
        existing.setPriority(updated.getPriority());
        existing.setStoryPoints(updated.getStoryPoints());
        existing.setIssueType(updated.getIssueType());
        return issueRepo.save(existing);
    }

    public void deleteIssue(Long id) {
        issueRepo.deleteById(id);
    }

    // -------- Status Update --------

    @Transactional
    public Issue updateStatus(Long issueId, IssueStatus newStatus, String performedBy) {
        Issue issue = getIssueById(issueId);
        issue.setIssueStatus(newStatus);
        issueRepo.save(issue);

        // Log status change as a comment
        IssueComment comment = new IssueComment();
        comment.setIssueId(issueId);
        comment.setAuthor(performedBy);
        comment.setBody("Status changed to: " + newStatus);
        commentRepo.save(comment);

        return issue;
    }

    // -------- Comments --------

    public IssueComment addComment(Long issueId, String author, String body) {
        // Verify issue exists
        getIssueById(issueId);

        IssueComment comment = new IssueComment();
        comment.setIssueId(issueId);
        comment.setAuthor(author);
        comment.setBody(body);
        return commentRepo.save(comment);
    }

    public List<IssueComment> getComments(Long issueId) {
        return commentRepo.findByIssueIdOrderByCreatedAtDesc(issueId);
    }

    // -------- Assignment --------

    public Issue assignIssue(Long issueId, String assigneeEmail) {
        Issue issue = getIssueById(issueId);
        issue.setAssigneeEmail(assigneeEmail);
        return issueRepo.save(issue);
    }
}
