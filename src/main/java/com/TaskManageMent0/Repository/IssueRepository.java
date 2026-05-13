package com.TaskManageMent0.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.TaskManageMent0.Entity.Issue;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    // Get backlog: issues with no sprint, ordered by backlog position
    @Query("SELECT i FROM Issue i WHERE i.projectId = :projectId AND i.sprintId IS NULL ORDER BY i.backLogPosition ASC")
    List<Issue> findByProjectIdAndSprintIsIsNullOrderedByBackLogPosition(@Param("projectId") Long projectId);

    // Get all issues in a sprint
    List<Issue> findBySprintId(Long sprintId);

    // Get all issues in a project
    List<Issue> findByProjectId(Long projectId);

    // Get all stories under an epic
    List<Issue> findByEpicId(Long epicId);

    // Get all subtasks under a parent issue
    List<Issue> findByParentIssueId(Long parentIssueId);

    // Get issues assigned to a user
    List<Issue> findByAssigneeEmail(String assigneeEmail);
}
