package com.billye5.bonus.performance.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.performance.dto.PerformanceReviewRequest;
import com.billye5.bonus.performance.dto.PerformanceReviewResponse;
import com.billye5.bonus.performance.dto.PerformanceReviewUpdateRequest;
import com.billye5.bonus.performance.service.PerformanceReviewService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@PreAuthorize("hasRole('HR')")             // 整個 Controller 只有 HR 能用
@RequestMapping("/api/performance-reviews")
public class PerformanceReviewController {

    private final PerformanceReviewService performanceReviewService;

    public PerformanceReviewController(PerformanceReviewService performanceReviewService) {
        this.performanceReviewService = performanceReviewService;
    }

    @GetMapping                                           // GET /api/performance-reviews?periodId=1
    public List<PerformanceReviewResponse> findByPeriod(@RequestParam Long periodId) {
        return performanceReviewService.findByPeriod(periodId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PerformanceReviewResponse create(@Valid @RequestBody PerformanceReviewRequest request) {
        return performanceReviewService.create(request);
    }

    @PutMapping("/{id}")
    public PerformanceReviewResponse changeGrade(@PathVariable Long id,
                                                 @Valid @RequestBody PerformanceReviewUpdateRequest request) {
        return performanceReviewService.changeGrade(id, request.grade());
    }
}
