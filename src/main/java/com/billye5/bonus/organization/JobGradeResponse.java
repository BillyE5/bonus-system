package com.billye5.bonus.organization;

public record JobGradeResponse(Long id, String name) {

    static JobGradeResponse from(JobGrade g) {
        return new JobGradeResponse(g.getId(), g.getName());
    }
}
