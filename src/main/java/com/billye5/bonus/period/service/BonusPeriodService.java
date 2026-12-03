package com.billye5.bonus.period.service;

import com.billye5.bonus.common.BadRequestException;
import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.period.dto.BonusPeriodRequest;
import com.billye5.bonus.period.dto.BonusPeriodResponse;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.period.repository.BonusPeriodRepository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BonusPeriodService {

    private final BonusPeriodRepository bonusPeriodRepository;

    public BonusPeriodService(BonusPeriodRepository bonusPeriodRepository) {
        this.bonusPeriodRepository = bonusPeriodRepository;
    }

    @Transactional(readOnly = true)
    public List<BonusPeriodResponse> findAll() {
        return bonusPeriodRepository.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream()  // 新的期間排前面
                .map(BonusPeriodResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BonusPeriodResponse findById(Long id) {
        return BonusPeriodResponse.from(getById(id));
    }

    public BonusPeriod getById(Long id) {                     // 給考績、計算模組取 Entity 用
        return bonusPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到獎金期間 id=" + id));
    }

    @Transactional
    public BonusPeriodResponse create(BonusPeriodRequest request) {
        if (request.startDate().isAfter(request.endDate())) {  // 跨欄位檢查：@NotNull 這類單欄位註解做不到
            throw new BadRequestException("開始日不可晚於結束日");
        }
        if (bonusPeriodRepository.existsByName(request.name())) {
            throw new DuplicateNameException("期間名稱已存在");
        }
        BonusPeriod period = new BonusPeriod(request.name(), request.startDate(), request.endDate());
        return BonusPeriodResponse.from(bonusPeriodRepository.save(period));
    }
}
