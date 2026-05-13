package com.TaskManageMent0.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.TaskManageMent0.Service.ReportService;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/burndown/{sprintId}")
    public ResponseEntity<Map<String, Object>> getBurnDown(@PathVariable Long sprintId) {
        return ResponseEntity.ok(reportService.burnDownData(sprintId));
    }

    @GetMapping("/velocity/{projectId}")
    public ResponseEntity<Map<String, Object>> getVelocity(@PathVariable Long projectId) {
        return ResponseEntity.ok(reportService.velocity(projectId));
    }

    @GetMapping("/sprint/{sprintId}")
    public ResponseEntity<Map<String, Object>> getSprintReport(@PathVariable Long sprintId) {
        return ResponseEntity.ok(reportService.sprintReport(sprintId));
    }

    @GetMapping("/epic/{epicId}")
    public ResponseEntity<Map<String, Object>> getEpicReport(@PathVariable Long epicId) {
        return ResponseEntity.ok(reportService.epicProgessReport(epicId));
    }

    @GetMapping("/cumulative/{sprintId}")
    public ResponseEntity<Map<String, Object>> getCumulativeFlow(@PathVariable Long sprintId) {
        return ResponseEntity.ok(reportService.cumulativeFlow(sprintId));
    }

    @GetMapping("/workload/{sprintId}")
    public ResponseEntity<Map<String, Object>> getWorkloadReport(@PathVariable Long sprintId) {
        return ResponseEntity.ok(reportService.workLodDistribution(sprintId));
    }
}
