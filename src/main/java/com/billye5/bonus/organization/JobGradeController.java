package com.billye5.bonus.organization;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/job-grades")                // 網址慣例：小寫、多個字用 - 連接、複數
public class JobGradeController {

    private final JobGradeService jobGradeService;

    public JobGradeController(JobGradeService jobGradeService) {
        this.jobGradeService = jobGradeService;
    }

    record JobGradeRequest(
            @NotBlank(message = "職級名稱必填")
            @Size(max = 100, message = "職級名稱不可超過 {max} 字")
            String name) {}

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
