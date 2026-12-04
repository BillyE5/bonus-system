package com.billye5.bonus.rule.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.rule.dto.BonusRuleRequest;
import com.billye5.bonus.rule.dto.BonusRuleResponse;
import com.billye5.bonus.rule.dto.BonusRuleSummaryResponse;
import com.billye5.bonus.rule.service.BonusRuleService;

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
@RequestMapping("/api/bonus-rules")
public class BonusRuleController {

    private final BonusRuleService bonusRuleService;

    public BonusRuleController(BonusRuleService bonusRuleService) {
        this.bonusRuleService = bonusRuleService;
    }

    @GetMapping
    public List<BonusRuleSummaryResponse> findAll() {
        return bonusRuleService.findAll();
    }

    @GetMapping("/{id}")
    public BonusRuleResponse findById(@PathVariable Long id) {
        return bonusRuleService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BonusRuleResponse create(@Valid @RequestBody BonusRuleRequest request) {
        return bonusRuleService.create(request);
    }
}
