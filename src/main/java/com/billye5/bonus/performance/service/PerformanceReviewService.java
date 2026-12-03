package com.billye5.bonus.performance.service;

import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.InvalidStateException;
import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.EmployeeStatus;
import com.billye5.bonus.organization.service.EmployeeService;
import com.billye5.bonus.performance.dto.PerformanceReviewRequest;
import com.billye5.bonus.performance.dto.PerformanceReviewResponse;
import com.billye5.bonus.performance.entity.PerformanceReview;
import com.billye5.bonus.performance.repository.PerformanceReviewRepository;
import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.period.service.BonusPeriodService;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerformanceReviewService {

    private final PerformanceReviewRepository performanceReviewRepository;
    private final EmployeeService employeeService;
    private final BonusPeriodService bonusPeriodService;

    public PerformanceReviewService(PerformanceReviewRepository performanceReviewRepository,
                                    EmployeeService employeeService,
                                    BonusPeriodService bonusPeriodService) {
        this.performanceReviewRepository = performanceReviewRepository;
        this.employeeService = employeeService;
        this.bonusPeriodService = bonusPeriodService;
    }

    @Transactional(readOnly = true)
    public List<PerformanceReviewResponse> findByPeriod(Long periodId) {
        bonusPeriodService.getById(periodId);                 // 期間不存在 → 404，而不是回空陣列
        return performanceReviewRepository.findByPeriodId(periodId).stream()
                .map(PerformanceReviewResponse::from)
                .toList();
    }

    @Transactional
    public PerformanceReviewResponse create(PerformanceReviewRequest request) {
        if (performanceReviewRepository.existsByEmployeeIdAndBonusPeriodId(
                request.employeeId(), request.bonusPeriodId())) {
            throw new DuplicateNameException("這位員工在這個期間已經有考績，請改用修改");
        }
        Employee employee = employeeService.getById(request.employeeId());
        if (employee.getStatus() == EmployeeStatus.RESIGNED) {
            throw new InvalidStateException("已離職員工不可新增考績");
        }
        BonusPeriod period = bonusPeriodService.getById(request.bonusPeriodId());
        PerformanceReview review = new PerformanceReview(employee, period, request.grade());
        return PerformanceReviewResponse.from(performanceReviewRepository.save(review));
    }

    @Transactional
    public PerformanceReviewResponse changeGrade(Long id, PerformanceGrade grade) {
        PerformanceReview review = performanceReviewRepository.findDetailById(id)
                .orElseThrow(() -> new NotFoundException("找不到考績 id=" + id));
        review.changeGrade(grade);                             // Dirty checking：交易結束自動 UPDATE
        return PerformanceReviewResponse.from(review);
    }
}
