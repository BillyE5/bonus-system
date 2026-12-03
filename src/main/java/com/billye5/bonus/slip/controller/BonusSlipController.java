package com.billye5.bonus.slip.controller;

import com.billye5.bonus.slip.dto.BonusSlipAdjustRequest;
import com.billye5.bonus.slip.dto.BonusSlipResponse;
import com.billye5.bonus.slip.dto.CalculationResultResponse;
import com.billye5.bonus.slip.service.BonusCalculationService;
import com.billye5.bonus.slip.service.BonusSlipService;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bonus-slips")
public class BonusSlipController {

    private final BonusCalculationService bonusCalculationService;
    private final BonusSlipService bonusSlipService;

    public BonusSlipController(BonusCalculationService bonusCalculationService, BonusSlipService bonusSlipService) {
        this.bonusCalculationService = bonusCalculationService;
        this.bonusSlipService = bonusSlipService;
    }

    @PostMapping("/calculate")                          // POST /api/bonus-slips/calculate?periodId=1（可重複執行＝重算）
    public CalculationResultResponse calculate(@RequestParam Long periodId) {
        return bonusCalculationService.calculate(periodId);
    }

    @GetMapping                                         // GET /api/bonus-slips?periodId=1
    public List<BonusSlipResponse> findByPeriod(@RequestParam Long periodId) {
        return bonusSlipService.findByPeriod(periodId);
    }

    @GetMapping("/{id}")
    public BonusSlipResponse findById(@PathVariable Long id) {
        return bonusSlipService.findById(id);
    }

    @PutMapping("/{id}")                                // 手動調整金額，要帶 version
    public BonusSlipResponse adjust(@PathVariable Long id, @Valid @RequestBody BonusSlipAdjustRequest request) {
        return bonusSlipService.adjust(id, request);
    }
}
