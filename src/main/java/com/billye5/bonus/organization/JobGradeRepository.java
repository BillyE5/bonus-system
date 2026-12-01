package com.billye5.bonus.organization;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobGradeRepository extends JpaRepository<JobGrade, Long> {
    boolean existsByName(String name);
}
