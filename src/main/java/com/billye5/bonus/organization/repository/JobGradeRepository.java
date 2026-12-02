package com.billye5.bonus.organization.repository;

import com.billye5.bonus.organization.entity.JobGrade;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobGradeRepository extends JpaRepository<JobGrade, Long> {
    boolean existsByName(String name);
}
