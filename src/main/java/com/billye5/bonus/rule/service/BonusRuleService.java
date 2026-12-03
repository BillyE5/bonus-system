package com.billye5.bonus.rule.service;

import com.billye5.bonus.common.BadRequestException;
import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.InvalidStateException;
import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.organization.service.JobGradeService;
import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.rule.dto.BonusRuleRequest;
import com.billye5.bonus.rule.dto.BonusRuleResponse;
import com.billye5.bonus.rule.dto.BonusRuleSummaryResponse;
import com.billye5.bonus.rule.dto.JobGradeCoefficientRequest;
import com.billye5.bonus.rule.dto.PerformanceCoefficientRequest;
import com.billye5.bonus.rule.entity.BonusRule;
import com.billye5.bonus.rule.repository.BonusRuleRepository;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 規則只有「新增」和「查詢」，沒有修改。
 * 規則要改 → 新增一個版本。舊的獎金單記著當時用哪一版，才查得回當初怎麼算的（ADR 0004）。
 */
@Service
public class BonusRuleService {

    private final BonusRuleRepository bonusRuleRepository;
    private final JobGradeService jobGradeService;

    public BonusRuleService(BonusRuleRepository bonusRuleRepository, JobGradeService jobGradeService) {
        this.bonusRuleRepository = bonusRuleRepository;
        this.jobGradeService = jobGradeService;
    }

    @Transactional(readOnly = true)
    public List<BonusRuleSummaryResponse> findAll() {
        return bonusRuleRepository.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream()
                .map(BonusRuleSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BonusRuleResponse findById(Long id) {
        BonusRule rule = bonusRuleRepository.findDetailById(id)
                .orElseThrow(() -> new NotFoundException("找不到獎金規則 id=" + id));
        return BonusRuleResponse.from(rule);
    }

    @Transactional
    public BonusRuleResponse create(BonusRuleRequest request) {
        if (request.startDate().isAfter(request.endDate())) {
            throw new BadRequestException("生效日不可晚於失效日");
        }
        if (bonusRuleRepository.existsByVersionName(request.versionName())) {
            throw new DuplicateNameException("規則版本名稱已存在");
        }
        if (bonusRuleRepository.existsOverlapping(request.startDate(), request.endDate())) {
            // 擋在新增時：同一天只能有一版規則有效，計算時才不會不知道要用哪一版
            throw new InvalidStateException("生效期間與現有規則重疊");
        }
        checkNoDuplicateJobGrade(request.jobGradeCoefficients());
        checkAllPerformanceGrades(request.performanceCoefficients());

        BonusRule rule = new BonusRule(
                request.versionName(), request.startDate(), request.endDate(), request.baseAmount());
        for (JobGradeCoefficientRequest c : request.jobGradeCoefficients()) {
            rule.addJobGradeCoefficient(jobGradeService.getById(c.jobGradeId()), c.coefficient());
        }
        for (PerformanceCoefficientRequest c : request.performanceCoefficients()) {
            rule.addPerformanceCoefficient(c.grade(), c.coefficient());
        }
        return BonusRuleResponse.from(bonusRuleRepository.save(rule));   // cascade：係數跟著一起存
    }

    /**
     * 找出這個期間要套用的規則（4-3）。
     * 規則必須「完整涵蓋」期間；新增規則時已經擋掉重疊，這裡多檢查一次是防呆（例如有人直接改資料庫）。
     */
    public BonusRule findApplicableRule(BonusPeriod period) {
        List<BonusRule> rules = bonusRuleRepository.findCovering(period.getStartDate(), period.getEndDate());
        if (rules.isEmpty()) {
            throw new InvalidStateException("找不到涵蓋期間「" + period.getName() + "」的獎金規則");
        }
        if (rules.size() > 1) {
            throw new InvalidStateException("期間「" + period.getName() + "」同時符合多版規則，請檢查規則設定");
        }
        return rules.getFirst();
    }

    private void checkNoDuplicateJobGrade(List<JobGradeCoefficientRequest> coefficients) {
        Set<Long> seen = new HashSet<>();
        for (JobGradeCoefficientRequest c : coefficients) {
            if (!seen.add(c.jobGradeId())) {                 // add 回傳 false = 已經有了
                throw new BadRequestException("職級係數重複：jobGradeId=" + c.jobGradeId());
            }
        }
    }

    private void checkAllPerformanceGrades(List<PerformanceCoefficientRequest> coefficients) {
        Set<PerformanceGrade> seen = EnumSet.noneOf(PerformanceGrade.class);
        for (PerformanceCoefficientRequest c : coefficients) {
            if (!seen.add(c.grade())) {
                throw new BadRequestException("績效係數重複：" + c.grade());
            }
        }
        if (seen.size() != PerformanceGrade.values().length) {   // A、B、C、D 每一級都要有
            throw new BadRequestException("績效係數必須包含 A、B、C、D 四個等級");
        }
    }
}
