package com.TaskManageMent0.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.TaskManageMent0.Entity.Project;
import com.TaskManageMent0.Repository.ProjectRepository;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepo;

    public Project createProject(Project project) {
        if (projectRepo.existsByProjectKey(project.getProjectKey())) {
            throw new RuntimeException("Project key already exists: " + project.getProjectKey());
        }
        return projectRepo.save(project);
    }

    public List<Project> getAllProjects() {
        return projectRepo.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + id));
    }

    public Project updateProject(Long id, Project updated) {
        Project existing = getProjectById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return projectRepo.save(existing);
    }

    public void deleteProject(Long id) {
        projectRepo.deleteById(id);
    }
}
