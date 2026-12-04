package com.billye5.bonus.slip.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.billye5.bonus.slip.dto.BonusSlipAdjustRequest;
import com.billye5.bonus.slip.dto.BonusSlipResponse;
import com.billye5.bonus.slip.dto.CalculationResultResponse;
import com.billye5.bonus.slip.service.BonusCalculationService;
import com.billye5.bonus.slip.service.BonusSlipService;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@PreAuthorize("hasRole('HR')")             // 整個 Controller 只有 HR 能用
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

    /** 員工查自己的獎金單：employeeId 從 token 取，不從參數取 → 改網址也看不到別人的 */
    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")                // 方法上的設定會蓋過 class 上的 hasRole('HR')
    public List<BonusSlipResponse> findMine(@AuthenticationPrincipal Jwt jwt) {
        Long employeeId = ((Number) jwt.getClaim("employeeId")).longValue();
        return bonusSlipService.findByEmployee(employeeId);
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
