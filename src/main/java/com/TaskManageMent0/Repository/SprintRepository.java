package com.TaskManageMent0.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.TaskManageMent0.Entity.Sprint;
import com.TaskManageMent0.Enum.SprintState;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByProjectId(Long projectId);

    List<Sprint> findByProjectIdAndState(Long projectId, SprintState state);

}
