package com.TaskManageMent0.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.*;

import com.TaskManageMent0.Enum.SprintState;

import lombok.*;

@Entity
@Table(name = "sprints")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Sprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sprintName;

    private Long projectId;

    @Enumerated(EnumType.STRING)
    private SprintState state = SprintState.PLANNED;

    private LocalDate startDate;
    private LocalDate endDate;

    private String goal;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSprintName() { return sprintName; }
    public void setSprintName(String sprintName) { this.sprintName = sprintName; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public SprintState getState() { return state; }
    public void setState(SprintState state) { this.state = state; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
