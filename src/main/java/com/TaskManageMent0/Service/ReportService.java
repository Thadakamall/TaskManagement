package com.TaskManageMent0.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.TaskManageMent0.Entity.Issue;
import com.TaskManageMent0.Entity.Sprint;
import com.TaskManageMent0.Enum.IssueStatus;
import com.TaskManageMent0.Enum.SprintState;
import com.TaskManageMent0.Repository.IssueRepository;
import com.TaskManageMent0.Repository.SprintRepository;

@Service
public class ReportService {

    @Autowired
    private IssueRepository issueRepo;

    @Autowired
    private SprintRepository sprintRepo;

    // Burn Down Chart: remaining issues per day in a sprint
    public Map<String, Object> burnDownData(Long sprintId) {
        Sprint sprint = sprintRepo.findById(sprintId)
                .orElseThrow(() -> new RuntimeException("Sprint not found: " + sprintId));

        List<Issue> issues = issueRepo.findBySprintId(sprintId);
        int total = issues.size();

        Map<String, Integer> chart = new LinkedHashMap<>();

        LocalDate start = sprint.getStartDate() != null ? sprint.getStartDate() : LocalDate.now();
        LocalDate end = sprint.getEndDate() != null ? sprint.getEndDate() : LocalDate.now();

        // Fixed: count done issues per day based on updatedAt date
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            final LocalDate currentDay = d;
            long doneByThisDay = issues.stream()
                    .filter(i -> i.getIssueStatus() == IssueStatus.DONE)
                    .filter(i -> i.getUpdatedAt() != null && !i.getUpdatedAt().toLocalDate().isAfter(currentDay))
                    .count();
            chart.put(d.toString(), total - (int) doneByThisDay);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("sprintId", sprintId);
        result.put("sprintName", sprint.getSprintName());
        result.put("totalIssues", total);
        result.put("burnDown", chart);
        return result;
    }

    // Velocity Report: completed issues per sprint
    public Map<String, Object> velocity(Long projectId) {
        List<Sprint> completed = sprintRepo.findByProjectId(projectId).stream()
                .filter(s -> s.getState() == SprintState.COMPLETE)
                .collect(Collectors.toList());

        Map<String, Integer> velocityMap = new LinkedHashMap<>();
        for (Sprint s : completed) {
            int done = (int) issueRepo.findBySprintId(s.getId()).stream()
                    .filter(i -> i.getIssueStatus() == IssueStatus.DONE)
                    .count();
            velocityMap.put(s.getSprintName(), done);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("projectId", projectId);
        result.put("completedSprints", completed.size());
        result.put("velocity", velocityMap);
        return result;
    }

    // Sprint Report: summary of done vs not-done
    public Map<String, Object> sprintReport(Long sprintId) {
        List<Issue> issues = issueRepo.findBySprintId(sprintId);

        long completedIssue = issues.stream()
                .filter(i -> i.getIssueStatus() == IssueStatus.DONE)
                .count();
        long notCompletedIssue = issues.size() - completedIssue;

        Map<String, Object> result = new HashMap<>();
        result.put("sprintId", sprintId);
        result.put("totalIssues", issues.size());
        result.put("completedIssues", completedIssue);
        result.put("notCompletedIssues", notCompletedIssue);
        result.put("completionPercent", issues.isEmpty() ? 0 : (completedIssue * 100 / issues.size()));
        return result;
    }

    // Epic Progress Report
    public Map<String, Object> epicProgessReport(Long epicId) {
        List<Issue> stories = issueRepo.findByEpicId(epicId);

        long done = stories.stream()
                .filter(i -> i.getIssueStatus() == IssueStatus.DONE)
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("epicId", epicId);
        result.put("totalStories", stories.size());
        result.put("completedStories", done);
        result.put("progressPercent", stories.isEmpty() ? 0 : (done * 100 / stories.size()));
        return result;
    }

    // Cumulative Flow Diagram: count of issues in each status
    public Map<String, Object> cumulativeFlow(Long sprintId) {
        List<Issue> issues = issueRepo.findBySprintId(sprintId);

        Map<String, Long> cfd = issues.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getIssueStatus() != null ? i.getIssueStatus().name() : "UNKNOWN",
                        Collectors.counting()));

        Map<String, Object> result = new HashMap<>();
        result.put("sprintId", sprintId);
        result.put("cumulativeFlow", cfd);
        return result;
    }

    // Workload Distribution: issues per assignee
    public Map<String, Object> workLodDistribution(Long sprintId) {
        List<Issue> issues = issueRepo.findBySprintId(sprintId);

        Map<String, Long> load = issues.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getAssigneeEmail() != null ? i.getAssigneeEmail() : "UNASSIGNED",
                        Collectors.counting()));

        Map<String, Object> result = new HashMap<>();
        result.put("sprintId", sprintId);
        result.put("workload", load);
        return result;
    }
}
