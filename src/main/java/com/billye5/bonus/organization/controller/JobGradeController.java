package com.billye5.bonus.organization.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.organization.dto.JobGradeRequest;
import com.billye5.bonus.organization.dto.JobGradeResponse;
import com.billye5.bonus.organization.service.JobGradeService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@PreAuthorize("hasRole('HR')")             // 整個 Controller 只有 HR 能用
@RequestMapping("/api/job-grades")                // 網址慣例：小寫、多個字用 - 連接、複數
public class JobGradeController {

    private final JobGradeService jobGradeService;

    public JobGradeController(JobGradeService jobGradeService) {
        this.jobGradeService = jobGradeService;
    }

    @GetMapping
    public List<JobGradeResponse> findAll() {
        return jobGradeService.findAll();
    }

    @GetMapping("/{id}")
    public JobGradeResponse findById(@PathVariable Long id) {
        return jobGradeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobGradeResponse create(@Valid @RequestBody JobGradeRequest request) {
        return jobGradeService.create(request.name());
    }
}
