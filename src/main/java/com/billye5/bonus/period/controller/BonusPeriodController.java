package com.billye5.bonus.period.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.period.dto.BonusPeriodRequest;
import com.billye5.bonus.period.dto.BonusPeriodResponse;
import com.billye5.bonus.period.service.BonusPeriodService;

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
@RequestMapping("/api/bonus-periods")
public class BonusPeriodController {

    private final BonusPeriodService bonusPeriodService;

    public BonusPeriodController(BonusPeriodService bonusPeriodService) {
        this.bonusPeriodService = bonusPeriodService;
    }

    @GetMapping
    public List<BonusPeriodResponse> findAll() {
        return bonusPeriodService.findAll();
    }

    @GetMapping("/{id}")
    public BonusPeriodResponse findById(@PathVariable Long id) {
        return bonusPeriodService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BonusPeriodResponse create(@Valid @RequestBody BonusPeriodRequest request) {
        return bonusPeriodService.create(request);
    }
}
