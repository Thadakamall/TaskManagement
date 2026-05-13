package com.TaskManageMent0.Service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.Sprint;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Enum.SprintState;
import com.TaskManageMent0.Repository.IssueRepository;
import com.TaskManageMent0.Repository.SprintRepository;

@Service
public class SprintService {

    @Autowired
    private SprintRepository sprintRepo;

    @Autowired
    private IssueRepository issueRepo;

    public Sprint createSprint(Sprint sprint) {
        sprint.setState(SprintState.PLANNED);
        return sprintRepo.save(sprint);
    }

    public List<Sprint> getSprintsByProject(Long projectId) {
        return sprintRepo.findByProjectId(projectId);
    }

    public Sprint getSprintById(Long id) {
        return sprintRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Sprint not found: " + id));
    }

    @Transactional
    public Sprint startSprint(Long sprintId) {
        Sprint sprint = getSprintById(sprintId);

        if (sprint.getState() != SprintState.PLANNED) {
            throw new RuntimeException("Sprint is not in PLANNED state. Current state: " + sprint.getState());
        }

        // Check no other active sprint for same project
        List<Sprint> activeSprints = sprintRepo.findByProjectIdAndState(sprint.getProjectId(), SprintState.ACTIVE);
        if (!activeSprints.isEmpty()) {
            throw new RuntimeException("Another sprint is already ACTIVE for this project.");
        }

        sprint.setState(SprintState.ACTIVE);
        if (sprint.getStartDate() == null) {
            sprint.setStartDate(LocalDate.now());
        }

        return sprintRepo.save(sprint);
    }

    @Transactional
    public Sprint completeSprint(Long sprintId) {
        Sprint sprint = getSprintById(sprintId);

        if (sprint.getState() != SprintState.ACTIVE) {
            throw new RuntimeException("Sprint is not ACTIVE. Current state: " + sprint.getState());
        }

        sprint.setState(SprintState.COMPLETE);
        sprint.setEndDate(LocalDate.now());

        // Move incomplete issues back to backlog
        List<Issue> issues = issueRepo.findBySprintId(sprintId);
        for (Issue issue : issues) {
            if (issue.getIssueStatus() != IssueStatus.DONE) {
                issue.setSprintId(null);
                issue.setBackLogPosition(999); // goes to bottom of backlog
                issueRepo.save(issue);
            }
        }

        return sprintRepo.save(sprint);
    }

    public Sprint updateSprint(Long id, Sprint updated) {
        Sprint existing = getSprintById(id);
        existing.setSprintName(updated.getSprintName());
        existing.setGoal(updated.getGoal());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        return sprintRepo.save(existing);
    }

    public void deleteSprint(Long id) {
        sprintRepo.deleteById(id);
    }
}
