package com.billye5.bonus.period.repository;

import com.billye5.bonus.period.entity.BonusPeriod;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BonusPeriodRepository extends JpaRepository<BonusPeriod, Long> {
    boolean existsByName(String name);
}
