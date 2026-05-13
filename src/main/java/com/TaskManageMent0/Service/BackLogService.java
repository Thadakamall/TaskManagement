package com.TaskManageMent0.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.Sprint;
import com.TaskManageMent0.Enum.IssueType;
import com.TaskManageMent0.Enum.SprintState;
import com.TaskManageMent0.Repository.IssueRepository;
import com.TaskManageMent0.Repository.SprintRepository;

@Service
public class BackLogService {

    @Autowired
    private SprintRepository sprintRepo;

    @Autowired
    private IssueRepository issueRepo;

    // Get all backlog issues (not assigned to any sprint)
    public List<Issue> getBackLog(Long projectId) {
        return issueRepo.findByProjectIdAndSprintIsIsNullOrderedByBackLogPosition(projectId);
    }

    // Reorder backlog by providing ordered list of issue IDs
    @Transactional
    public void recorderBackLog(Long projectId, List<Long> orderedIssueId) {
        int pos = 0;
        for (Long issueId : orderedIssueId) {
            Issue issue = issueRepo.findById(issueId)
                    .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));
            issue.setBackLogPosition(pos++);
            issueRepo.save(issue);
        }
    }

    // Move issue from backlog to a sprint
    @Transactional
    public Issue addIssueToSprint(Long issueId, Long sprintId) {
        Issue issue = issueRepo.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));

        Sprint sprint = sprintRepo.findById(sprintId)
                .orElseThrow(() -> new RuntimeException("Sprint not found: " + sprintId));

        SprintState state = sprint.getState();
        if (state != SprintState.PLANNED && state != SprintState.ACTIVE) {
            throw new RuntimeException("Cannot add issue to sprint in state: " + state);
        }

        issue.setSprintId(sprintId);
        issue.setBackLogPosition(null);
        return issueRepo.save(issue);
    }

    // Get backlog in hierarchy: EPIC -> STORY -> SUBTASK
    @Transactional(readOnly = true)
    public Map<String, Object> getBackLogHierArchy(Long projectId) {
        List<Issue> backLog = getBackLog(projectId);

        Map<Long, Map<String, Object>> epicMap = new LinkedHashMap<>();
        Map<Long, Issue> storyMap = new HashMap<>();

        // Step 1: Collect EPICs
        for (Issue issue : backLog) {
            if (issue.getIssueType() == IssueType.EPIC) {
                Map<String, Object> epicData = new LinkedHashMap<>();
                epicData.put("epic", issue);
                epicData.put("stories", new ArrayList<Issue>());
                epicData.put("subTasks", new HashMap<Long, List<Issue>>());
                epicMap.put(issue.getId(), epicData);
            }
            if (issue.getIssueType() == IssueType.STORY) {
                storyMap.put(issue.getId(), issue);
            }
        }

        // Step 2: Attach STORYs to EPICs
        for (Issue issue : backLog) {
            if (issue.getIssueType() == IssueType.STORY) {
                Long epicId = issue.getEpicId();
                if (epicId != null && epicMap.containsKey(epicId)) {
                    List<Issue> stories = (List<Issue>) epicMap.get(epicId).get("stories");
                    stories.add(issue);
                }
            }
        }

        // Step 3: Attach SUBTASKs to their parent STORY's EPIC
        for (Issue issue : backLog) {
            if (issue.getIssueType() == IssueType.SUBTASK) {
                Long parentId = issue.getParentIssueId();
                if (parentId != null && storyMap.containsKey(parentId)) {
                    for (Map<String, Object> epicData : epicMap.values()) {
                        List<Issue> stories = (List<Issue>) epicData.get("stories");
                        boolean belongsToEpic = stories.stream().anyMatch(s -> s.getId().equals(parentId));
                        if (belongsToEpic) {
                            Map<Long, List<Issue>> subMap = (Map<Long, List<Issue>>) epicData.get("subTasks");
                            subMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(issue);
                            break;
                        }
                    }
                }
            }
        }

        return Collections.singletonMap("epics", epicMap);
    }
}
