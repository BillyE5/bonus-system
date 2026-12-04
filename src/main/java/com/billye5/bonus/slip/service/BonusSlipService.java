package com.billye5.bonus.slip.service;

import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.period.service.BonusPeriodService;
import com.billye5.bonus.slip.dto.BonusSlipAdjustRequest;
import com.billye5.bonus.slip.dto.BonusSlipResponse;
import com.billye5.bonus.slip.entity.BonusSlip;
import com.billye5.bonus.slip.repository.BonusSlipRepository;

import java.util.List;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BonusSlipService {

    private final BonusSlipRepository bonusSlipRepository;
    private final BonusPeriodService bonusPeriodService;

    public BonusSlipService(BonusSlipRepository bonusSlipRepository, BonusPeriodService bonusPeriodService) {
        this.bonusSlipRepository = bonusSlipRepository;
        this.bonusPeriodService = bonusPeriodService;
    }

    @Transactional(readOnly = true)
    public List<BonusSlipResponse> findByPeriod(Long periodId) {
        bonusPeriodService.getById(periodId);                    // 期間不存在 → 404
        return bonusSlipRepository.findDetailsByPeriodId(periodId).stream()
                .map(BonusSlipResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BonusSlipResponse> findByEmployee(Long employeeId) {
        return bonusSlipRepository.findDetailsByEmployeeId(employeeId).stream()
                .map(BonusSlipResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BonusSlipResponse findById(Long id) {
        return BonusSlipResponse.from(getDetail(id));
    }

    /**
     * 手動調整金額（樂觀鎖示範）。
     * 情境：HR 小明、小華同時打開同一張獎金單（都拿到 version=0）
     *   小明先存 → version 變 1
     *   小華再存，帶的還是 version=0 → 對不上 → 409，請他重新整理
     */
    @Transactional
    public BonusSlipResponse adjust(Long id, BonusSlipAdjustRequest request) {
        BonusSlip slip = getDetail(id);
        if (slip.getVersion() != request.version()) {             // 使用者看到的已經是舊資料
            throw new ObjectOptimisticLockingFailureException(BonusSlip.class, id);
        }
        slip.adjustAmount(request.amount());
        bonusSlipRepository.flush();          // 立刻送出 UPDATE；@Version 在這裡檢查，version 也在這裡 +1
        return BonusSlipResponse.from(slip);  // 所以回傳的 version 是新的
    }

    private BonusSlip getDetail(Long id) {
        return bonusSlipRepository.findDetailById(id)
                .orElseThrow(() -> new NotFoundException("找不到獎金單 id=" + id));
    }
}
