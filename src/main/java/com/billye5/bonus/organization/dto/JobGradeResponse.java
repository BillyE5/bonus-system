package com.billye5.bonus.organization.dto;

import com.billye5.bonus.organization.entity.JobGrade;

public record JobGradeResponse(Long id, String name) {

    public static JobGradeResponse from(JobGrade g) {
        return new JobGradeResponse(g.getId(), g.getName());
    }
}
